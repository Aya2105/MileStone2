/** One perfume and its stock counts (TOPIC: Variables and data types). */
public class Perfume {
    private final String code;
    private final String name;
    private final String fragrance;
    private int bottles;
    private int packaging;
    private int sprays;

    public Perfume(String code, String name, String fragrance, int bottles, int packaging, int sprays) {
        this.code = code;
        this.name = name;
        this.fragrance = fragrance;
        this.bottles = bottles;
        this.packaging = packaging;
        this.sprays = sprays;
    }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getFragrance() { return fragrance; }
    public int getBottles() { return bottles; }

    /** Returns the count for BOTTLE, PACKAGING or SPRAY (TOPIC: Selection - switch). */
    public int getCount(String itemType) {
        switch (itemType) {
            case "BOTTLE": return bottles;
            case "PACKAGING": return packaging;
            case "SPRAY": return sprays;
            default: return 0;
        }
    }

    /** Changes a count by delta (positive adds, negative removes). Callers check limits first. */
    public void changeCount(String itemType, int delta) {
        switch (itemType) {
            case "BOTTLE": bottles += delta; break;
            case "PACKAGING": packaging += delta; break;
            case "SPRAY": sprays += delta; break;
            default: break;
        }
    }
}