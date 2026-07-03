<?php

namespace App\Infrastructure\Http\Middleware;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use Psr\Http\Server\RequestHandlerInterface as RequestHandler;
use Slim\Psr7\Response as SlimResponse;
use Firebase\JWT\JWT;
use Firebase\JWT\Key;
use App\Domain\Repositories\UserRepositoryInterface;

class JwtMiddleware
{
    private string $jwtSecret;
    private UserRepositoryInterface $userRepository;

    public function __construct(string $jwtSecret, UserRepositoryInterface $userRepository)
    {
        $this->jwtSecret = $jwtSecret;
        $this->userRepository = $userRepository;
    }

    public function __invoke(Request $request, RequestHandler $handler): Response
    {
        $header = $request->getHeaderLine('Authorization');

        // 1. Validar que la cabecera exista
        if (empty($header)) {
            return $this->unauthorizedResponse('Token not provided');
        }

        // 2. Extraer el token de forma segura (sin expresiones regulares problemáticas)
        $token = trim(str_ireplace('Bearer ', '', $header));

        // 3. Validar estrictamente la estructura del JWT (debe tener exactamente 3 segmentos separados por 2 puntos)
        $segments = explode('.', $token);
        if (count($segments) !== 3) {
            return $this->unauthorizedResponse('Invalid token: Wrong number of segments');
        }

        try {
            // 4. Decodificar el JWT usando la clave secreta
            $decoded = JWT::decode($token, new Key($this->jwtSecret, 'HS256'));
            
            $userId = $decoded->sub ?? null;
            if (empty($userId)) {
                return $this->unauthorizedResponse('Invalid token: sub claim is empty');
            }

            // 5. Validar estrictamente contra la base de datos usando el UUID del 'sub'
            $user = $this->userRepository->findById($userId);
            if (!$user) {
                return $this->unauthorizedResponse('Invalid token: user not found in database');
            }

            // 6. Si todo es correcto, inyectar el user_id para los controladores
            $request = $request->withAttribute('user_id', $userId);
        } catch (\Exception $e) {
            return $this->unauthorizedResponse('Invalid token: ' . $e->getMessage());
        }

        return $handler->handle($request);
    }

    private function unauthorizedResponse(string $message): Response
    {
        $response = new SlimResponse();
        // Estructura de error estándar solicitada por el contrato
        $payload = [
            'status' => 'error',
            'code' => 'UNAUTHORIZED',
            'message' => $message
        ];
        $response->getBody()->write(json_encode($payload));
        return $response->withHeader('Content-Type', 'application/json')->withStatus(401);
    }
}
