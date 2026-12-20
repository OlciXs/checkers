package logic;

public final class MoveParser {
    private MoveParser() {}

    public static int[] parse(String text) throws GameException {
        if (text == null) {
            throw new GameException(ErrorType.INVALID_FORMAT);
        }

        text = text.trim().toUpperCase();
        if (text.isEmpty()) {
            throw new GameException(ErrorType.INVALID_FORMAT);
        }

        String[] points = text.split("-", -1);
        if (points.length < 2) {
            throw new GameException(ErrorType.INVALID_FORMAT);
        }

        int[] path = new int[points.length * 2];
        for (int i = 0; i < points.length; i++) {
            String point = points[i];
            if (point.length() != 2) {
                throw new GameException(ErrorType.INVALID_FORMAT);
            }

            char colChar = point.charAt(0);
            char rowChar = point.charAt(1);
            if (colChar < 'A' || colChar > 'H'
                    || rowChar < '1' || rowChar > '8') {
                throw new GameException(ErrorType.INVALID_FORMAT);
            }

            path[i * 2] = rowChar - '1';
            path[i * 2 + 1] = colChar - 'A';
        }

        return path;
    }
}
