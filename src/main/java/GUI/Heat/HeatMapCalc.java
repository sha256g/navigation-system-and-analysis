package GUI.Heat;

import Algorithms.Controller;
import Algorithms.RoutingEngine;
import Database.Queries;
import Graph.*;
import Objects.GTFSObj.Stop;
import org.jxmapviewer.viewer.GeoPosition;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static Algorithms.RoutingUtils.findNearestStop;

public class HeatMapCalc {
    private Stop nearestStop;
    private Graph graph;
    private double maxTime = 0.0;
    Map<GeoPosition, Double> timeMap = new HashMap<>();
    List<Stop> allStops = new ArrayList<>();

    public HeatMapCalc(GeoPosition position) {
        graph = Graph.getGraph();
        getNearestStop(position);
    }

    private void getNearestStop(GeoPosition position) {
        String dbPath = new RoutingEngine().getDbPath();
        allStops = new Queries(dbPath).getAllStops();
        nearestStop = findNearestStop(allStops, position.getLatitude(), position.getLongitude());
        calcTimeMapFromPoint();
    }

    private void calcTimeMapFromPoint() {
        Controller controller = new Controller(allStops);
        Map<String, Node> allNodes = graph.getNodes();

        List<GeoPosition> gridCenters = new HeatGridGenerator(4).generateGridCenters();
        double startLat = nearestStop.getStopLat();
        double startLon = nearestStop.getStopLon();
        String depTime = "08:00";
        for (GeoPosition center : gridCenters) {
            // calc time from source to stop and store time
            double endLat = center.getLatitude();
            double endLon = center.getLongitude();
            double time = controller.durationChoice(startLat, startLon, endLat, endLon, depTime);
            timeMap.put(center, time);
        }
        //finds the max time in the map
        maxTime = timeMap.values()
                .stream()
                .max(Double::compareTo)
                .orElse(1.0);

        timeMap.replaceAll((key, value) -> value / maxTime);
    }

    public Map<GeoPosition, Double> getTimeMap() {
        return timeMap;
    }
}
