package webserver.core.handler;

public abstract class DynamicHandler<T> extends AbstractHandler<T> {
    public abstract String getHandlingPath();
}
