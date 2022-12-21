package Server.Game.View;

public interface UI {

    void message(String message);

    void messageWarning(String message);

    void messageError(String message);

    void printObjectState(Object object);
}
