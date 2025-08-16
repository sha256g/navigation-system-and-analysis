package Objects.GTFSObj;

import java.util.Map;

public class RouteInfo {
    String operator;
    String shortName;
    String longName;
    String headSign;

    /**
     * Constructs a RouteInfo with given operator and naming details.
     *
     * @param operator  agency or operator name
     * @param shortName abbreviated route name
     * @param longName  full route name
     * @param headSign  trip headsign text
     */
    public RouteInfo(String operator, String shortName, String longName, String headSign) {
        this.operator = operator;
        this.shortName = shortName;
        this.longName = longName;
        this.headSign = headSign;
    }

    /** @return agency or operator name */
    public String getOperator() {
        return operator;
    }

    /** @return abbreviated route name */
    public String getShortName() {
        return shortName;
    }

    /** @return full route name */
    public String getLongName() {
        return longName;
    }

    /** @return trip headsign text */
    public String getHeadSign() {
        return headSign;
    }

    /**
     * Serializes this object to a JSON-like map structure.
     *
     * @return map containing route info fields
     */
    public Map<String, Object> toJson() {
        return Map.of(
                "operator", operator,
                "shortName", shortName,
                "longName", longName,
                "headSign", headSign);
    }
}
