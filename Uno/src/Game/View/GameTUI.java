package Game.View;

public class GameTUI implements UI { // to eliminate the need of system.out (should not be in any other class)
    @Override
    public void message(String message) {
        System.out.println(message);
    }

    @Override
    public void messageWarning(String message) {
        System.out.println(message);
    }

    @Override
    public void messageError(String message) {
        System.out.println(message);
    }

    @Override
    public void printObjectState(Object object) {
        System.out.println(object.toString());
    }
}
