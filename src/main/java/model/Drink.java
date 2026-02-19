package model;

public class Drink extends Item {

    private Drink(Builder builder) {
        super(builder);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder extends Item.Builder<Builder> {

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        public Drink build() {
            return new Drink(this);
        }
    }
}
