package hu.rushhour.io;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Vehicle;
import hu.rushhour.service.BoardValidator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoardTextRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardTextRepository.class);
    private final BoardValidator validator;

    public BoardTextRepository(BoardValidator validator) {
        this.validator = Objects.requireNonNull(validator, "A validator nem lehet null.");
    }

    public BoardState load(Path path) throws IOException {
        List<String> rawLines = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<String> lines = new ArrayList<>();
        for (String line : rawLines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                lines.add(trimmed);
            }
        }
        if (lines.size() < 4) {
            throw new IllegalArgumentException("Hianyos palyafajl: " + path);
        }

        String[] dims = lines.get(0).split("\\s+");
        if (dims.length != 2) {
            throw new IllegalArgumentException("Ervenytelen meret sor: " + lines.get(0));
        }
        int rows = Integer.parseInt(dims[0]);
        int cols = Integer.parseInt(dims[1]);

        Coordinate exitA = parseExit(lines.get(1), "EXIT_A");
        Coordinate exitB = parseExit(lines.get(2), "EXIT_B");

        List<Vehicle> vehicles = new ArrayList<>();
        for (int i = 3; i < lines.size(); i++) {
            vehicles.add(parseVehicle(lines.get(i)));
        }

        BoardState state = new BoardState(rows, cols, exitA, exitB, vehicles);
        validator.validate(state);
        LOGGER.info("Palya sikeresen betoltve: {}", path);
        return state;
    }

    public void save(BoardState state, Path path) throws IOException {
        validator.validate(state);
        List<String> lines = new ArrayList<>();
        lines.add("# Rush Hour NxM mentett palyaallas");
        lines.add(state.getRows() + " " + state.getCols());
        lines.add("EXIT_A " + state.getExitA().getRow() + " " + state.getExitA().getCol());
        lines.add("EXIT_B " + state.getExitB().getRow() + " " + state.getExitB().getCol());
        for (Vehicle vehicle : state.getVehicles()) {
            String orient = vehicle.getOrientation() == Orientation.HORIZONTAL ? "H" : "V";
            lines.add(vehicle.getId() + " " + vehicle.getRow() + " " + vehicle.getCol()
                    + " " + vehicle.getLength() + " " + orient);
        }
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, lines, StandardCharsets.UTF_8);
        LOGGER.info("Palya sikeresen elmentve szovegfajlba: {}", path);
    }

    private Coordinate parseExit(String line, String expectedPrefix) {
        String[] parts = line.split("\\s+");
        if (parts.length != 3 || !parts[0].equalsIgnoreCase(expectedPrefix)) {
            throw new IllegalArgumentException("Ervenytelen kijarat sor: " + line);
        }
        return new Coordinate(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    private Vehicle parseVehicle(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 5 || parts[0].length() != 1) {
            throw new IllegalArgumentException("Ervenytelen jarmu sor: " + line);
        }
        char id = parts[0].charAt(0);
        int row = Integer.parseInt(parts[1]);
        int col = Integer.parseInt(parts[2]);
        int length = Integer.parseInt(parts[3]);
        Orientation orientation = switch (parts[4].toUpperCase()) {
            case "H", "HORIZONTAL" -> Orientation.HORIZONTAL;
            case "V", "VERTICAL" -> Orientation.VERTICAL;
            default -> throw new IllegalArgumentException("Ismeretlen orientacio: " + parts[4]);
        };
        return new Vehicle(id, row, col, length, orientation);
    }
}