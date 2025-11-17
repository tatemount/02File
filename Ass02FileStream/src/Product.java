import java.io.IOException;
import java.io.RandomAccessFile;

public class Product {
    public static final int NAME_SIZE = 35;
    public static final int DESC_SIZE = 75;
    public static final int ID_SIZE = 6;
    // bytes: each char = 2 bytes, plus 8 bytes for double cost
    public static final int RECORD_SIZE = (NAME_SIZE + DESC_SIZE + ID_SIZE) * 2 + 8;

    private String id;
    private String name;
    private String description;
    private double cost;

    public Product(String id, String name, String description, double cost) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.cost = cost;
    }

    // getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getCost() { return cost; }

    // pads or trims a string to exactly length chars
    private static String pad(String s, int length) {
        if (s.length() > length) {
            return s.substring(0, length);
        }
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
    }

    // write this product to the given RandomAccessFile at current file pointer
    public void writeToRAF(RandomAccessFile raf) throws IOException {
        raf.writeChars(pad(name, NAME_SIZE));
        raf.writeChars(pad(description, DESC_SIZE));
        raf.writeChars(pad(id, ID_SIZE));
        raf.writeDouble(cost);
    }

    // read a product from the given RAF at current file pointer
    public static Product readFromRAF(RandomAccessFile raf) throws IOException {
        char[] buf = new char[NAME_SIZE];
        for (int i = 0; i < NAME_SIZE; i++) {
            buf[i] = raf.readChar();
        }
        String name = new String(buf).trim();

        buf = new char[DESC_SIZE];
        for (int i = 0; i < DESC_SIZE; i++) {
            buf[i] = raf.readChar();
        }
        String desc = new String(buf).trim();

        buf = new char[ID_SIZE];
        for (int i = 0; i < ID_SIZE; i++) {
            buf[i] = raf.readChar();
        }
        String id = new String(buf).trim();

        double cost = raf.readDouble();
        return new Product(id, name, desc, cost);
    }

    @Override
    public String toString() {
        return String.format("ID:%s  Name:%s  Desc:%s  Cost:%.2f",
                id, name, description, cost);
    }
}
