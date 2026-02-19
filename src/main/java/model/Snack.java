package model;

public class Snack extends Item {

    private Snack(Builder builder) {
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
        public Snack build() {
            return new Snack(this);
        }
    }
}
