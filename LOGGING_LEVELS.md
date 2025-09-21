# Logger Properties

## File Location

`src/main/resources/simplelogger.properties`

## Property Format

`org.slf4j.simpleLogger.defaultLogLevel=[LEVEL]`

## Accepted Logging Levels

Replace the value of the logging level desired into the `[LEVEL]` placeholder ensuring that there are no square 
brackets, quotes or backticks present.

- `trace` -  Allows logging of `trace`, `debug`, `info`, `warn` and `error` messages
- `debug` -  Allows logging of `debug`, `info`, `warn` and `error` messages
- `info` -  Allows logging of `info`, `warn` and `error` messages
- `warn` -  Allows logging of `warn` and `error` messages
- `error` -  Allows logging of `error` messages

Using the accepted logging levels provided above, these are the fully formatted properties that can be coppied and 
pasted into the `simplelogger.properties` file

- `org.slf4j.simpleLogger.defaultLogLevel=trace`
- `org.slf4j.simpleLogger.defaultLogLevel=debug`
- `org.slf4j.simpleLogger.defaultLogLevel=info`
- `org.slf4j.simpleLogger.defaultLogLevel=warn`
- `org.slf4j.simpleLogger.defaultLogLevel=error`

