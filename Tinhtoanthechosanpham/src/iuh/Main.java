package iuh;

public class Main {

    // ================= CONTEXT =================
    static class ProductContext {
        private ProductState state;
        private double price;

        public ProductContext(ProductState state, double price) {
            this.state = state;
            this.price = price;
        }

        public void setState(ProductState state) {
            this.state = state;
        }

        public double getPrice() {
            return price;
        }

        public void calculateTax() {
            state.handle(this);
        }
    }

    // ================= STATE =================
    interface ProductState {
        void handle(ProductContext context);
    }

    // ================= STRATEGY =================
    interface TaxStrategy {
        double calculate(double price);
    }

    static class VATStrategy implements TaxStrategy {
        public double calculate(double price) {
            return price * 0.1; // 10%
        }
    }

    static class ConsumptionTaxStrategy implements TaxStrategy {
        public double calculate(double price) {
            return price * 0.05; // 5%
        }
    }

    static class LuxuryTaxStrategy implements TaxStrategy {
        public double calculate(double price) {
            return price * 0.2; // 20%
        }
    }

    // ================= DECORATOR =================
    static abstract class TaxDecorator implements TaxStrategy {
        protected TaxStrategy strategy;

        public TaxDecorator(TaxStrategy strategy) {
            this.strategy = strategy;
        }
    }

    static class LoggingDecorator extends TaxDecorator {

        public LoggingDecorator(TaxStrategy strategy) {
            super(strategy);
        }

        public double calculate(double price) {
            System.out.println("[LOG] Tính thuế...");
            double tax = strategy.calculate(price);
            System.out.println("[LOG] Thuế = " + tax);
            return tax;
        }
    }

    // Decorator để cộng thêm nhiều loại thuế
    static class CombinedTaxDecorator extends TaxDecorator {

        private TaxStrategy extraStrategy;

        public CombinedTaxDecorator(TaxStrategy base, TaxStrategy extra) {
            super(base);
            this.extraStrategy = extra;
        }

        public double calculate(double price) {
            return strategy.calculate(price) + extraStrategy.calculate(price);
        }
    }

    // ================= STATES =================

    // Sản phẩm thường
    static class NormalProductState implements ProductState {
        public void handle(ProductContext context) {
            TaxStrategy tax = new LoggingDecorator(
                    new CombinedTaxDecorator(
                            new VATStrategy(),
                            new ConsumptionTaxStrategy()
                    )
            );

            double result = tax.calculate(context.getPrice());
            System.out.println("Tổng thuế (SP thường): " + result);
        }
    }

    // Sản phẩm xa xỉ
    static class LuxuryProductState implements ProductState {
        public void handle(ProductContext context) {
            TaxStrategy tax = new LoggingDecorator(
                    new CombinedTaxDecorator(
                            new VATStrategy(),
                            new LuxuryTaxStrategy()
                    )
            );

            double result = tax.calculate(context.getPrice());
            System.out.println("Tổng thuế (SP xa xỉ): " + result);
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {

        // Sản phẩm thường
        ProductContext normalProduct =
                new ProductContext(new NormalProductState(), 1000);

        normalProduct.calculateTax();

        System.out.println("\n------------------\n");

        // Sản phẩm xa xỉ
        ProductContext luxuryProduct =
                new ProductContext(new LuxuryProductState(), 1000);

        luxuryProduct.calculateTax();
    }
}