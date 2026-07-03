<?php

namespace App\Domain\Repositories;

use App\Domain\Models\Payment;

interface PaymentRepositoryInterface
{
    public function findById(string $id): ?Payment;
    public function findByUserId(string $userId): array;
    public function save(Payment $payment): Payment;
    public function update(Payment $payment): bool;
}
