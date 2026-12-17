package facebook;

import java.io.Serializable;

public class test implements Serializable {
    private static final long serialVersionUID = 1L; // Recommended for Serializable classes
    private String name;
    private int value;

    public test(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String toString() {
        return "MyClass{name='" + name + "', value=" + value + "}";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}
