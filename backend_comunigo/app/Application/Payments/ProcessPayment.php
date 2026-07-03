<?php

namespace App\Application\Payments;

use App\Domain\Models\Payment;
use App\Domain\Repositories\PaymentRepositoryInterface;
use App\Domain\Repositories\UserRepositoryInterface;
use App\Domain\Repositories\EntityRepositoryInterface;

class ProcessPayment
{
    private PaymentRepositoryInterface $paymentRepository;
    private UserRepositoryInterface $userRepository;
    private EntityRepositoryInterface $entityRepository;

    public function __construct(
        PaymentRepositoryInterface $paymentRepository,
        UserRepositoryInterface $userRepository,
        EntityRepositoryInterface $entityRepository
    ) {
        $this->paymentRepository = $paymentRepository;
        $this->userRepository = $userRepository;
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $senderUserId, string $receiverUserId, float $amount, string $currency, string $method): Payment
    {
        if ($senderUserId === $receiverUserId) {
            throw new \Exception("Acción no permitida: debe ser a un usuario distinto");
        }

        // Logic to validate user and entity
        $user = $this->userRepository->findById($senderUserId);
        if (!$user) {
            throw new \Exception("Sender not found");
        }

        if ($receiverUserId) {
            $entity = $this->userRepository->findById($receiverUserId); // A simplified check
            if (!$entity) {
                throw new \Exception("Receiver not found", 404);
            }
        }

        // Create payment (UUID will be generated in repository if not provided)
        $payment = new Payment($senderUserId, $receiverUserId, $amount, $method, 'pending', null, date('Y-m-d H:i:s'));
        $savedPayment = $this->paymentRepository->save($payment);

        // Process actual payment logic with gateway if needed...
        // ...

        $savedPayment->complete();
        $this->paymentRepository->update($savedPayment);

        return $savedPayment;
    }
}
