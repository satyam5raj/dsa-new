Understand the problem first

Imagine we are building an ecommerce platform 
A customer purchases a product worth 5000 rupees.
The customer can pay using - UPI, credit/debit card, Net banking, Wallet
We initially integrate razorpay, later the business wants to integrate Stripe, PayPal, and CashFree.
Our system should support all these providers without rewriting the entire payment business logic.

Functional requirements :-
create payment - Initiate payment for an order
process payment -process through a selected provider
payment status - pending, success, failed, refunded
Refund - refund a successful payment
payment history - retrive past transactions
webhooks - receive provider payment updates
retry - handle recoverable failures
idempotency - prevent duplicate payment creation 

Non-functional requirements :-
secure payment processing
mantainable and extensible architecture
handle concurrent requests
reliable transaction records
support multiple payment providers
avoid duplicate charges

High level architecture - 
POST /payments -> Payment Controller -> Payment Service -> Payment Gateway Interface -> Payment Repository

We are going to design the application so that PaymentService doesn't know weather the actual payment is processed by Razorpay or Stripe.

Classes and Objects :-
Payment - represents a payment
Payment transaction - represents an individual processing attempt
Payment service - coordinates payment opreations 
Payment Gateway - defines the payment provider contract
Razorpay Gateway - Integrates with razorpay
Stripe Gateway - Integrates with stripe
Payment repository - handles payment persistance
Refund Service - handles refunds
PaymentWebhookService - handles provider webhook events
