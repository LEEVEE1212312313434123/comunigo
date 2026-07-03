<?php

namespace App\Application\Payments;

use App\Domain\Repositories\PaymentRepositoryInterface;

class ListPayments
{
    private PaymentRepositoryInterface $paymentRepository;

    public function __construct(PaymentRepositoryInterface $paymentRepository)
    {
        $this->paymentRepository = $paymentRepository;
    }

    public function execute(string $userId): array
    {
        $payments = $this->paymentRepository->findByUserId($userId);
        
        $result = [];
        foreach ($payments as $payment) {
            $result[] = [
                'id' => $payment->getId(),
                'sender_user_id' => $payment->getSenderUserId(),
                'receiver_user_id' => $payment->getReceiverUserId(),
                'amount' => $payment->getAmount(),
                'payment_method' => $payment->getPaymentMethod(),
                'status' => $payment->getStatus(),
                'created_at' => $payment->getCreatedAt()
            ];
        }
        return $result;
    }
}
