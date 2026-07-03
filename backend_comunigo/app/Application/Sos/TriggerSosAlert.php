<?php

namespace App\Application\Sos;

use App\Domain\Repositories\FriendRepositoryInterface;
use App\Domain\Repositories\UserRepositoryInterface;

class TriggerSosAlert
{
    private FriendRepositoryInterface $friendRepository;
    private UserRepositoryInterface $userRepository;
    private $fcmService;

    public function __construct(FriendRepositoryInterface $friendRepository, UserRepositoryInterface $userRepository, $fcmService)
    {
        $this->friendRepository = $friendRepository;
        $this->userRepository = $userRepository;
        $this->fcmService = $fcmService;
    }

    public function execute(string $userId, float $latitude, float $longitude): bool
    {
        // 1. Obtener contactos SOS del usuario
        $sosContacts = $this->friendRepository->findSosContactsByOwnerId($userId);
        
        // 2. Obtener datos del remitente
        $ownerUser = $this->userRepository->findById($userId);
        $senderName = $ownerUser ? $ownerUser->getName() : "Alguien";
        $senderPhone = $ownerUser ? $ownerUser->getPhone() : "";
        $senderEmail = $ownerUser ? $ownerUser->getEmail() : "";
        
        $tokens = [];
        
        // 3. Extraer Firebase Tokens de los usuarios que ya usan la app (tienen friendUserId)
        foreach ($sosContacts as $contact) {
            $friendUserId = $contact->getFriendUserId();
            if ($friendUserId) {
                $targetUser = $this->userRepository->findById($friendUserId);
                if ($targetUser && $targetUser->getFirebaseToken()) {
                    $tokens[] = $targetUser->getFirebaseToken();
                }
            }
        }
        
        // 4. Disparar notificaciones si hay tokens
        if (!empty($tokens)) {
            $mapsLink = "https://maps.google.com/?q={$latitude},{$longitude}";
            $title = "¡Alerta SOS de {$senderName}!";
            $body = "Emergencia. Ubicación actual: {$mapsLink}";
            $timestamp = date('Y-m-d H:i:s');

            $data = [
                'sender_name' => $senderName,
                'sender_phone' => $senderPhone,
                'sender_email' => $senderEmail,
                'lat' => $latitude,
                'lng' => $longitude,
                'timestamp' => $timestamp
            ];

            $this->fcmService->sendMulticast($tokens, $title, $body, $data);
        }

        return true;
    }
}
