package model;

public abstract class Item {

    protected final String name;
    protected final String code;
    protected final int price;

    protected Item(Builder<?> builder) {
        this.name = builder.name;
        this.code = builder.code;
        this.price = builder.price;
    }

    public String getCode() { return code; }
    public int getPrice() { return price; }
    public String getName() { return name; }

    // BUILDER

    public abstract static class Builder<T extends Builder<T>> {

        private String name;
        private String code;
        private int price;

        public T name(String name) {
            this.name = name;
            return self();
        }

        public T code(String code) {
            this.code = code;
            return self();
        }

        public T price(int price) {
            this.price = price;
            return self();
        }

        protected abstract T self();

        public abstract Item build();
    }
}
