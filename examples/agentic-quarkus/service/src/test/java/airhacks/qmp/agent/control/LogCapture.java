package airhacks.qmp.agent.control;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/// Collects what the step log writes, so that a test can read it.
public class LogCapture extends Handler {

    List<String> lines = new CopyOnWriteArrayList<>();
    SimpleFormatter formatter = new SimpleFormatter();

    public static LogCapture ofStepLog() {
        var capture = new LogCapture();
        Logger.getLogger(StepLog.class.getName()).addHandler(capture);
        return capture;
    }

    public String content() {
        return String.join("\n", this.lines);
    }

    @Override
    public void publish(LogRecord entry) {
        this.lines.add(this.formatter.formatMessage(entry));
    }

    @Override
    public void flush() {
    }

    @Override
    public void close() {
        Logger.getLogger(StepLog.class.getName()).removeHandler(this);
    }
}
