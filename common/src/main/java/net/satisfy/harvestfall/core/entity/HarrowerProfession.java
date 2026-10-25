package net.satisfy.harvestfall.core.entity;

public enum HarrowerProfession {
    FARMER("farmer"),
    SHEPHERD("shepherd"),
    BUTCHER("butcher"),
    MASON("mason"),
    CARTOGRAPHER("cartographer");

    private final String name;

    HarrowerProfession(String name) {
        this.name = name;
    }

    public String getSerializedName() {
        return this.name;
    }

    public static HarrowerProfession byId(int id) {
        HarrowerProfession[] values = values();
        return id >= 0 && id < values.length ? values[id] : FARMER;
    }
}
