<?php

namespace App\Application\Chat;

use App\Domain\Repositories\EntityRepositoryInterface;
use App\Domain\Repositories\UserRepositoryInterface;
use App\Domain\Repositories\FriendRepositoryInterface;
use App\Domain\Models\AppEntity;

class ProcessAiChat
{
    private $aiService;
    private EntityRepositoryInterface $entityRepository;
    private ?UserRepositoryInterface $userRepository;
    private ?FriendRepositoryInterface $friendRepository;

    public function __construct(
        $aiService, 
        EntityRepositoryInterface $entityRepository, 
        ?UserRepositoryInterface $userRepository = null,
        ?FriendRepositoryInterface $friendRepository = null
    ) {
        $this->aiService = $aiService;
        $this->entityRepository = $entityRepository;
        $this->userRepository = $userRepository;
        $this->friendRepository = $friendRepository;
    }

    public function execute(string $userId, string $message): string
    {
        // 1. Obtener historial reciente de chat (últimos 5 mensajes)
        $recentChatEntities = $this->entityRepository->findRecentByOwnerAndType($userId, 'chat_message', 5);
        $recentChatEntities = array_reverse($recentChatEntities); // Para orden cronológico correcto si vienen descendentes
        
        $historyText = "";
        foreach ($recentChatEntities as $entity) {
            $meta = $entity->getMetadata();
            if (isset($meta['role']) && isset($meta['content'])) {
                $historyText .= strtoupper($meta['role']) . ": " . $meta['content'] . "\n";
            }
        }

        // 2. Extraer contexto dinámico de app_entities (Rutas y medical_info)
        $routes = $this->entityRepository->findByOwnerAndType($userId, 'saved_route');
        $medical = $this->entityRepository->findByOwnerAndType($userId, 'medical_info');

        $userProfile = [];
        if ($this->userRepository) {
            $user = $this->userRepository->findById($userId);
            if ($user) {
                $userProfile = [
                    'name' => $user->getName(),
                    'email' => $user->getEmail(),
                    'phone' => $user->getPhone(),
                    'language' => $user->getLanguage()
                ];
            }
        }

        $friendsData = [];
        if ($this->friendRepository) {
            $friends = $this->friendRepository->findAllByOwnerId($userId);
            foreach($friends as $friend) {
                $friendsData[] = [
                    'alias_name' => $friend->getAliasName(),
                    'phone' => $friend->getPhone(),
                    'email' => $friend->getEmail(),
                    'is_favorite' => $friend->isFavorite(),
                    'is_sos_contact' => $friend->isSosContact()
                ];
            }
        }

        $contextMetadata = [
            'perfil_usuario' => $userProfile,
            'contactos_amigos' => $friendsData,
            'rutas_favoritas' => array_map(fn($e) => $e->getMetadata(), $routes),
            'informacion_medica' => array_map(fn($e) => $e->getMetadata(), $medical)
        ];

        // 3. Construir el prompt con contexto e historial
        $systemPrompt = "Eres un asistente de transporte y accesibilidad para ComuniGo, especializado en atender a personas con discapacidad y a sus familiares. Ayuda a los usuarios con rutas accesibles, horarios, tarifas y ubicaciones, adaptándote siempre a las necesidades de discapacidad del usuario o su familiar. Utiliza esta información de contexto para dar respuestas personalizadas, empáticas y precisas: " . json_encode($contextMetadata, JSON_UNESCAPED_UNICODE) . "\n\n";
        $systemPrompt .= "Historial reciente de la conversación:\n" . $historyText . "\n\n";
        $systemPrompt .= "USUARIO: " . $message;
        
        // 4. Generar respuesta usando el OpenAiService (que ahora usa cURL internamente con 'messages')
        // El servicio toma un solo 'prompt' como 'system' pero le estamos metiendo todo el user message ahi.
        // Lo ideal sería cambiar el servicio para que tome arreglos, pero funciona enviando el prompt consolidado.
        $reply = $this->aiService->generateResponse($systemPrompt);

        // 5. Guardar el mensaje del usuario y la respuesta de la IA en app_entities
        $userMsgEntity = new AppEntity($userId, 'chat_message', [
            'role' => 'user',
            'content' => $message,
        ]);
        $this->entityRepository->save($userMsgEntity);

        $aiMsgEntity = new AppEntity($userId, 'chat_message', [
            'role' => 'assistant',
            'content' => $reply
        ]);
        $this->entityRepository->save($aiMsgEntity);

        return $reply;
    }
}
