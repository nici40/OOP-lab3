# Lab 3 — The Car Station

Instructor reference for Part A and Track 1, built from the submitted Java Lab 2 project. Java 21 and the standard library are sufficient.

## Run in PowerShell

Open PowerShell in this directory.

```powershell
javac -encoding UTF-8 -d out src/main/java/org/example/*.java src/test/java/org/example/*.java
java -cp out org.example.StationMain examples/stations-good.conf
java -cp out org.example.StationMain examples/stations-broken.conf
java -cp out org.example.StationMain examples/stations-json.conf
```

The good and JSON configs should produce the counts in `examples/stats.json`, plus 10 served and 0 unserved. The broken run should report 3 served, 5 rejected, and 7 unserved. The last console line is the summary as a JSON object. The JSON configuration writes structured logs to `examples/structured.log`.

The fixture is hand-written and covers all five malformed-record examples, full queue fallback, a station without dining, and unserved cars. For a course generator run, put its output next to the configs or edit the `input` path. Set `input.seed` to the seed if you want the report to echo `SEED` from the generator output. Input and log paths are relative to the config file.

## Design choices

- `Logger` depends on `Sink` and `Formatter`. The Lab 2 constructors and shared threshold still work for existing callers. Loggers built by `LoggerFactory` use their configured threshold. A file sink without `log.file` defaults to `app.log`.
- The config retains station order. A malformed station entry is logged and skipped, matching the broken-config demonstration. A missing config, invalid global setting, or zero usable stations stops startup with a concise message.
- All three queues are FIFO. Empty dequeue throws `NoSuchElementException`. The third implementation uses two stacks and is selected with `two-stacks`.
- Dispatch drains the stations after every `serve.every` valid dispatch attempts and once more at end of input. Rejected input records do not advance that count.
- Total counts every record. Rejected counts invalid input. Unserved counts valid cars that could not be dispatched. The fuel, passenger, dining, and consumption totals describe served cars, so they can differ from the generator in the broken run.
- The JSON reader skips invalid records inside a valid JSON document. If the document cannot be parsed as JSON at all, it reports an input-file error.

## Lab 2 checks

```powershell
java -cp out org.example.Main
java -cp out org.example.SelfTest
```

Source entry points are in `src/main/java/org/example`. The Lab 2 chatbot remains available through `AgentMain`. The Lab 3 asynchronous logging bonus is left out of this reference.
