package order;

public class Main {

    // ================= STATE =================
    interface OrderState {
        void handle(OrderContext context);
    }

    static class OrderContext {
        private OrderState state;

        public OrderContext(OrderState state) {
            this.state = state;
        }

        public void setState(OrderState state) {
            this.state = state;
        }

        public void process() {
            state.handle(this);
        }
    }

    // ================= STRATEGY =================
    interface OrderStrategy {
        void execute();
    }

    static class ValidateStrategy implements OrderStrategy {
        public void execute() {
            System.out.println("Kiểm tra thông tin đơn hàng...");
        }
    }

    static class ShippingStrategy implements OrderStrategy {
        public void execute() {
            System.out.println("Đóng gói và vận chuyển...");
        }
    }

    static class CompleteStrategy implements OrderStrategy {
        public void execute() {
            System.out.println("Đơn hàng đã được giao.");
        }
    }

    static class CancelStrategy implements OrderStrategy {
        public void execute() {
            System.out.println("Hủy đơn hàng và hoàn tiền.");
        }
    }

    // ================= DECORATOR =================
    static abstract class StrategyDecorator implements OrderStrategy {
        protected OrderStrategy strategy;

        public StrategyDecorator(OrderStrategy strategy) {
            this.strategy = strategy;
        }
    }

    static class LoggingDecorator extends StrategyDecorator {

        public LoggingDecorator(OrderStrategy strategy) {
            super(strategy);
        }

        public void execute() {
            System.out.println("[LOG] Bắt đầu...");
            strategy.execute();
            System.out.println("[LOG] Kết thúc...");
        }
    }

    // ================= STATES =================
    static class NewState implements OrderState {
        public void handle(OrderContext context) {
            OrderStrategy strategy =
                    new LoggingDecorator(new ValidateStrategy());
            strategy.execute();

            context.setState(new ProcessingState());
        }
    }

    static class ProcessingState implements OrderState {
        public void handle(OrderContext context) {
            OrderStrategy strategy =
                    new LoggingDecorator(new ShippingStrategy());
            strategy.execute();

            context.setState(new DeliveredState());
        }
    }

    static class DeliveredState implements OrderState {
        public void handle(OrderContext context) {
            OrderStrategy strategy = new CompleteStrategy();
            strategy.execute();
        }
    }

    static class CancelledState implements OrderState {
        public void handle(OrderContext context) {
            OrderStrategy strategy =
                    new LoggingDecorator(new CancelStrategy());
            strategy.execute();
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {

        OrderContext order = new OrderContext(new NewState());

        order.process(); // Mới tạo
        order.process(); // Đang xử lý
        order.process(); // Đã giao

        // Test hủy đơn (nếu muốn)
        System.out.println("\n--- HỦY ĐƠN ---");
        order.setState(new CancelledState());
        order.process();
    }
}