enum PaymentStatus {
    PENDING = "PENDING",
    PROCESSING = "PROCESSING",
    SUCCESS = "SUCCESS",
    FAILED = "FAILED",
    REFUNDED = "REFUNDED"
}

class Payment {
    constructor(
        public readonly id: string,
        public readonly orderId: string,
        public readonly amount: number,
        public readonly currency: string,
        private status: PaymentStatus
    ) {}

    getStatus(): PaymentStatus {
        return this.status;
    }

    markAsProcessing(): void {
        this.status = PaymentStatus.PROCESSING;
    }

    markAsSuccessful(): void {
        this.status = PaymentStatus.SUCCESS;
    }

    markAsFailed(): void {
        this.status = PaymentStatus.FAILED;
    }

    markAsRefunded(): void {
        if(this.status != PaymentStatus.SUCCESS){
            throw new Error("Only successful payments can be refunded")
        }
        this.status = PaymentStatus.REFUNDED;
    }
}