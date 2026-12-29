package tinkers_create.part;

public enum PartType {
    FRAME,
    CORE,
    DRIVETRAIN;

    public String serializedName() {
        return name().toLowerCase();
    }
}
