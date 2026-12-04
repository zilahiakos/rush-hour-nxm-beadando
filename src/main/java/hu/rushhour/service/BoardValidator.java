package hu.rushhour.service;

import hu.rushhour.model.BoardState;
import hu.rushhour.model.Coordinate;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Vehicle;
import java.util.HashSet;
import java.util.Set;

public class BoardValidator {

    public void validate(BoardState state) {
        if (state == null) {
            throw new IllegalArgumentException("A palya allapota nem lehet null.");
        }
        if (state.getRows() <= 0 || state.getCols() <= 0) {
            throw new IllegalArgumentException("A tabla meretenek pozitiv egesz szamnak kell lennie.");
        }
        validateExitOnEdge(state, state.getExitA(), "A");
        validateExitOnEdge(state, state.getExitB(), "B");

        Set<Character> ids = new HashSet<>();
        Set<Coordinate> occupied = new HashSet<>();
        for (Vehicle vehicle : state.getVehicles()) {
            if (!ids.add(vehicle.getId())) {
                throw new IllegalArgumentException("Duplikalt jarmu azonosito: " + vehicle.getId());
            }
            for (Coordinate cell : vehicle.occupiedCells()) {
                if (!isWithinBounds(state, cell)) {
                    throw new IllegalArgumentException("A jarmu kilog a palyarol: " + vehicle.getId());
                }
                if (!occupied.add(cell)) {
                    throw new IllegalArgumentException("Atfedo jarmuvek a koordinatan: " + cell);
                }
            }
        }

        Vehicle heroA = state.findVehicle(BoardState.HUMAN_HERO_ID)
                .orElseThrow(() -> new IllegalArgumentException("Hianyzik az A celjarmu."));
        Vehicle heroB = state.findVehicle(BoardState.AI_HERO_ID)
                .orElseThrow(() -> new IllegalArgumentException("Hianyzik a B celjarmu."));

        validateHeroAlignment(heroA, state.getExitA());
        validateHeroAlignment(heroB, state.getExitB());
    }

    private void validateExitOnEdge(BoardState state, Coordinate exit, String label) {
        if (!isWithinBounds(state, exit)) {
            throw new IllegalArgumentException("A(z) " + label + " kijarat a palyan kivulre esik.");
        }
        boolean onEdge = exit.getRow() == 0
                || exit.getRow() == state.getRows() - 1
                || exit.getCol() == 0
                || exit.getCol() == state.getCols() - 1;
        if (!onEdge) {
            throw new IllegalArgumentException("A(z) " + label + " kijaratnak a tabla szelen kell lennie.");
        }
    }

    private void validateHeroAlignment(Vehicle hero, Coordinate exit) {
        if (hero.getOrientation() == Orientation.HORIZONTAL && hero.getRow() != exit.getRow()) {
            throw new IllegalArgumentException("A(z) " + hero.getId()
                    + " celjarmu nem a sajat kijaratanak soraban van.");
        }
        if (hero.getOrientation() == Orientation.VERTICAL && hero.getCol() != exit.getCol()) {
            throw new IllegalArgumentException("A(z) " + hero.getId()
                    + " celjarmu nem a sajat kijaratanak oszlopaban van.");
        }
    }

    private boolean isWithinBounds(BoardState state, Coordinate cell) {
        return cell.getRow() >= 0 && cell.getRow() < state.getRows()
                && cell.getCol() >= 0 && cell.getCol() < state.getCols();
    }
}