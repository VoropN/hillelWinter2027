# Technical Specification

Title: Automatic YAML and JSON File Conversion Utility with Processing Log

## 1. Purpose

Develop a utility that automatically detects and converts files in an input folder and records the result of every
processing attempt in a log.

## 2. Scope

The utility runs as a separate background process. It continuously monitors the input folder and processes new or
modified files of supported formats. Subdirectories are not processed.

File operations run sequentially so that the same file is never processed by two attempts at the same time.

## 3. Configuration and Directories

Before startup, the utility creates directories and files that do not yet exist:

- `input/` — input directory;
- `output/` — output directory;
- `processing.log` — log in the utility root or at a configured path.

Directory parameters may be configured with command-line arguments or a configuration file. By default, the relative
paths listed above are used. All text files are read and written using UTF-8 encoding.

## 4. Functional Requirements

- Check the input directory at least once per second or through a filesystem event mechanism.
- Detect new and modified files in the input directory.
- Determine the format from the file extension without regard to case:
  - `.yaml` and `.yml` — convert to `.json`;
  - `.json` — convert to `.yaml`.
- Store the result in the output directory with the same base name and the new extension:
  - `input/settings.yml` → `output/settings.json`;
  - `input/settings.yaml` → `output/settings.json`;
  - `input/settings.json` → `output/settings.yaml`.
- First write output data to a temporary file, then atomically rename it to the final file.
- Overwrite an existing file in the output directory when the resulting file name already exists.
- Do not process the same unchanged file again during the current utility run.
- Do not convert files with unsupported extensions; record each such file as an error.

## 5. File Readiness Detection

The utility must not process a file that is still being written to disk:

- compare the file size and last-modified timestamp;
- begin processing only when the file state remains unchanged across two consecutive checks;
- do not delete the input file after processing.

If a file changes during reading or conversion, the operation must be repeated using the current file version.

## 6. Log Format

For every processing attempt, the utility appends a line to `processing.log`. A text record must contain fields separated
by ` | `:

```text
2026-12-07T22:10:35.160-05:00 | settings.yml | YAML_TO_JSON | SUCCESS | output/settings.json
2026-12-07T22:10:35.160-05:00 | broken.json | JSON_TO_YAML | ERROR | Invalid JSON: line 3, column 8
2026-12-07T22:10:35.160-05:00 | report.txt | UNSUPPORTED | ERROR | Unsupported file extension: .txt
```

Every record must contain:

- the date and time in ISO-8601 format;
- the input file name without the input-directory path;
- the conversion direction or `UNSUPPORTED`;
- the result: `SUCCESS` or `ERROR`;
- the reason for success or failure.

An error record must contain a clear reason, such as a syntax error, failure to read the file, or failure to write the
output file.

The log is opened in append mode. If a log entry cannot be written, the utility must not report successful conversion
and must terminate the current operation with an error.

## 7. Error Handling Requirements

- Invalid YAML or JSON must not create an output file.
- Unsupported formats must be recorded in the log.
- An error in one file must not stop processing of subsequent files.
- Reading, parsing, serialization, and writing errors must be recorded in the log.
- Temporary files must not remain on disk after the operation completes or terminates.
- After restart, the utility must check all files in the input directory again.

## 8. Non-Functional Requirements

- Typical files up to 10 MB must be processed without data loss.
- The utility must not block access to directories while checking for new files.
- Output YAML and JSON must be syntactically valid and readable.
- Operation must not depend on external network services.

## 9. Acceptance Criteria

1. Adding `settings.yml` to an empty input directory creates `output/settings.json` with the corresponding data.
2. Adding `settings.yaml` creates `output/settings.json`.
3. Adding `settings.json` creates `output/settings.yaml`.
4. Invalid YAML and invalid JSON do not create output files and are recorded as `ERROR`.
5. A file with a `.txt` extension is recorded in the log as `UNSUPPORTED`.
6. Replacing a file with the same name overwrites the previous output file with the current content.
7. Modifying `settings.json` while the utility is running creates an output file with the current content.
8. The log contains one attempt for every processed operation and all mandatory fields.
9. An error in one file does not stop processing of subsequent files in the directory.
10. Restarting the utility does not create duplicate output files.
