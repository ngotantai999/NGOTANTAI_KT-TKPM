package iuh;

public class Main {

    // ================= CONTEXT =================
    static class PaymentContext {
        private PaymentState state;
        private double amount;

        public PaymentContext(PaymentState state, double amount) {
            this.state = state;
            this.amount = amount;
        }

        public void setState(PaymentState state) {
            this.state = state;
        }

        public double getAmount() {
            return amount;
        }

        public void processPayment(PaymentStrategy strategy) {
            state.handle(this, strategy);
        }
    }

    // ================= STATE =================
    interface PaymentState {
        void handle(PaymentContext context, PaymentStrategy strategy);
    }

    static class PendingState implements PaymentState {
        public void handle(PaymentContext context, PaymentStrategy strategy) {
            System.out.println("Đang xử lý thanh toán...");
            double finalAmount = strategy.pay(context.getAmount());
            System.out.println("Số tiền thanh toán: " + finalAmount);

            context.setState(new CompletedState());
        }
    }

    static class CompletedState implements PaymentState {
        public void handle(PaymentContext context, PaymentStrategy strategy) {
            System.out.println("Thanh toán đã hoàn tất.");
        }
    }

    static class FailedState implements PaymentState {
        public void handle(PaymentContext context, PaymentStrategy strategy) {
            System.out.println("Thanh toán thất bại.");
        }
    }

    // ================= STRATEGY =================
    interface PaymentStrategy {
        double pay(double amount);
    }

    static class CreditCardStrategy implements PaymentStrategy {
        public double pay(double amount) {
            System.out.println("Thanh toán bằng thẻ tín dụng");
            return amount;
        }
    }

    static class PaypalStrategy implements PaymentStrategy {
        public double pay(double amount) {
            System.out.println("Thanh toán bằng PayPal");
            return amount;
        }
    }

    // ================= DECORATOR =================
    static abstract class PaymentDecorator implements PaymentStrategy {
        protected PaymentStrategy strategy;

        public PaymentDecorator(PaymentStrategy strategy) {
            this.strategy = strategy;
        }
    }

    // Phí xử lý
    static class FeeDecorator extends PaymentDecorator {

        public FeeDecorator(PaymentStrategy strategy) {
            super(strategy);
        }

        public double pay(double amount) {
            double fee = amount * 0.05;
            System.out.println("Phí xử lý: " + fee);
            return strategy.pay(amount + fee);
        }
    }

    // Mã giảm giá
    static class DiscountDecorator extends PaymentDecorator {

        public DiscountDecorator(PaymentStrategy strategy) {
            super(strategy);
        }

        public double pay(double amount) {
            double discount = amount * 0.1;
            System.out.println("Giảm giá: -" + discount);
            return strategy.pay(amount - discount);
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {

        // Thanh toán bằng thẻ + phí + giảm giá
        PaymentStrategy payment1 =
                new FeeDecorator(
                        new DiscountDecorator(
                                new CreditCardStrategy()
                        )
                );

        PaymentContext context = new PaymentContext(new PendingState(), 1000);
        context.processPayment(payment1);

        System.out.println("\n------------------\n");

        // Thanh toán bằng PayPal (không thêm gì)
        PaymentStrategy payment2 = new PaypalStrategy();

        PaymentContext context2 = new PaymentContext(new PendingState(), 500);
        context2.processPayment(payment2);
    }
}