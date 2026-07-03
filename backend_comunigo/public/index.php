<?php
error_reporting(E_ALL & ~E_DEPRECATED & ~E_USER_DEPRECATED);

require __DIR__ . '/../vendor/autoload.php';

use DI\ContainerBuilder;
use Slim\Factory\AppFactory;
use Dotenv\Dotenv;
use App\Domain\Repositories\UserRepositoryInterface;
use App\Infrastructure\Persistence\Mysql\MysqlUserRepository;
use App\Domain\Repositories\StorageRepositoryInterface;
use App\Infrastructure\Services\LocalStorageAdapter;

// Cargar variables de entorno
$dotenv = Dotenv::createImmutable(__DIR__ . '/../');
$dotenv->safeLoad();

// Cargar configuraciones
$dbConfig = require __DIR__ . '/../config/database.php';
$pathsConfig = require __DIR__ . '/../config/paths.php';
$servicesConfig = require __DIR__ . '/../config/services.php';

// Configurar Inyección de Dependencias
$containerBuilder = new ContainerBuilder();
$containerBuilder->addDefinitions([
    PDO::class => function() use ($dbConfig) {
        $dsn = "mysql:host={$dbConfig['host']};dbname={$dbConfig['dbname']};charset={$dbConfig['charset']}";
        $pdo = new PDO($dsn, $dbConfig['user'], $dbConfig['password']);
        $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        $pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
        $pdo->setAttribute(PDO::ATTR_EMULATE_PREPARES, false); // Apagado por seguridad y rendimiento
        return $pdo;
    },
    UserRepositoryInterface::class => \DI\autowire(MysqlUserRepository::class),
]);

$container = $containerBuilder->build();

$container->set(\App\Domain\Repositories\FriendRepositoryInterface::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Persistence\Mysql\MysqlFriendRepository($c->get(PDO::class));
});
$container->set(\App\Domain\Repositories\EntityRepositoryInterface::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Persistence\Mysql\MysqlEntityRepository($c->get(PDO::class));
});
$container->set(\App\Domain\Repositories\PaymentRepositoryInterface::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Persistence\Mysql\MysqlPaymentRepository($c->get(PDO::class));
});
$container->set(\App\Domain\Repositories\StorageRepositoryInterface::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Services\LocalStorageAdapter(__DIR__ . '/images', 'http://10.0.2.2:8000/public/images');
});

// Services
$container->set('OpenAiService', function() {
    return new \App\Infrastructure\Services\OpenAiService($_ENV['OPENAI_API_KEY'] ?? 'dummy');
});
$container->set('FirebaseFcmService', function() {
    return new \App\Infrastructure\Services\FirebaseFcmService(__DIR__ . '/../config/comunigo3-firebase-adminsdk-fbsvc-8de2e8ec2d.json');
});

// Middleware
$container->set(\App\Infrastructure\Http\Middleware\JwtMiddleware::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Middleware\JwtMiddleware(
        $_ENV['JWT_SECRET'] ?? 'default_secret',
        $c->get(\App\Domain\Repositories\UserRepositoryInterface::class)
    );
});

// Controllers
$container->set(\App\Infrastructure\Http\Controllers\AuthController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\AuthController(
        $c->get(\App\Application\Auth\LoginUser::class),
        $c->get(\App\Application\Auth\RegisterUser::class),
        $_ENV['JWT_SECRET'] ?? 'default_secret',
        $c->get(\App\Domain\Repositories\UserRepositoryInterface::class)
    );
});
$container->set(\App\Infrastructure\Http\Controllers\ProfileController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\ProfileController(
        $c->get(\App\Application\Profile\GetProfileUser::class),
        new \App\Application\Profile\UpdateProfileUser(
            $c->get(\App\Domain\Repositories\UserRepositoryInterface::class),
            $c->get(\App\Domain\Repositories\EntityRepositoryInterface::class)
        ),
        new \App\Application\Profile\DeleteProfileUser($c->get(\App\Domain\Repositories\UserRepositoryInterface::class))
    );
});
$container->set(\App\Infrastructure\Http\Controllers\MediaController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\MediaController(
        $c->get(\App\Application\Media\UploadImage::class)
    );
});
$container->set(\App\Infrastructure\Http\Controllers\ChatController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\ChatController(
        new \App\Application\Chat\ProcessAiChat(
            $c->get('OpenAiService'),
            $c->get(\App\Domain\Repositories\EntityRepositoryInterface::class),
            $c->get(\App\Domain\Repositories\UserRepositoryInterface::class),
            $c->get(\App\Domain\Repositories\FriendRepositoryInterface::class)
        ),
        new \App\Application\Chat\ProcessAiAction($c->get('OpenAiService'))
    );
});
$container->set(\App\Infrastructure\Http\Controllers\FriendController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\FriendController(
        $c->get(\App\Application\Friends\AddFriend::class),
        new \App\Application\Sos\TriggerSosAlert(
            $c->get(\App\Domain\Repositories\FriendRepositoryInterface::class),
            $c->get(\App\Domain\Repositories\UserRepositoryInterface::class),
            $c->get('FirebaseFcmService')
        ),
        $c->get(\App\Application\Friends\ListFriends::class),
        $c->get(\App\Application\Friends\UpdateFriend::class),
        $c->get(\App\Application\Friends\DeleteFriend::class)
    );
});
$container->set(\App\Infrastructure\Http\Controllers\PaymentController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\PaymentController(
        $c->get(\App\Application\Payments\ProcessPayment::class),
        $c->get(\App\Application\Payments\ListPayments::class)
    );
});
$container->set(\App\Infrastructure\Http\Controllers\RouteController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\RouteController(
        new \App\Application\Maps\SaveRoute($c->get(\App\Domain\Repositories\EntityRepositoryInterface::class)),
        new \App\Application\Maps\ListRoutes($c->get(\App\Domain\Repositories\EntityRepositoryInterface::class))
    );
});
$container->set(\App\Infrastructure\Http\Controllers\CommunicationController::class, function(\Psr\Container\ContainerInterface $c) {
    return new \App\Infrastructure\Http\Controllers\CommunicationController(
        new \App\Application\Communication\SavePhrase($c->get(\App\Domain\Repositories\EntityRepositoryInterface::class)),
        new \App\Application\Communication\ListPhrases($c->get(\App\Domain\Repositories\EntityRepositoryInterface::class)),
        new \App\Application\Communication\UpdatePhrase($c->get(\App\Domain\Repositories\EntityRepositoryInterface::class)),
        new \App\Application\Communication\DeletePhrase($c->get(\App\Domain\Repositories\EntityRepositoryInterface::class))
    );
});

// Instanciar App
AppFactory::setContainer($container);
$app = AppFactory::create();
$app->setBasePath('/public');

// Middleware nativo de Slim para parseo del Body (json/form-data)
$app->addBodyParsingMiddleware();

// Middleware nativo para manejo de errores
$errorMiddleware = $app->addErrorMiddleware(true, true, true);
$errorMiddleware->setDefaultErrorHandler(function (
    \Psr\Http\Message\ServerRequestInterface $request,
    \Throwable $exception,
    bool $displayErrorDetails,
    bool $logErrors,
    bool $logErrorDetails
) use ($app) {
    $statusCode = 500;
    
    if ($exception instanceof \Slim\Exception\HttpException) {
        $statusCode = $exception->getCode();
        $payload = [
            'error' => $exception->getMessage(),
            'file' => $exception->getFile(),
            'line' => $exception->getLine(),
            'trace' => $exception->getTraceAsString()
        ];
    } elseif ($exception instanceof \PDOException) {
        $statusCode = 500;
        $payload = [
            'error' => 'Database Error', 
            'message' => $exception->getMessage(),
            'file' => $exception->getFile(),
            'line' => $exception->getLine(),
            'trace' => $exception->getTraceAsString()
        ];
    } else {
        $payload = [
            'error' => $exception->getMessage(),
            'file' => $exception->getFile(),
            'line' => $exception->getLine(),
            'trace' => $exception->getTraceAsString()
        ];
    }

    if (!isset($payload['error']) && !isset($payload['message'])) {
        $payload = ['error' => $exception->getMessage()];
    }

    $response = $app->getResponseFactory()->createResponse();
    $response->getBody()->write(json_encode($payload));

    return $response->withStatus($statusCode)->withHeader('Content-Type', 'application/json');
});

// Cargar Rutas
$routes = require __DIR__ . '/../routes/api.php';
$routes($app);

// Ejecutar Aplicación
$app->run();
