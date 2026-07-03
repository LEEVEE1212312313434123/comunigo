<?php

$environment = $_ENV['APP_ENV'] ?? 'development';

if ($environment === 'production') {
    return [
        'upload_dir' => '/home/images/',
        'public_url' => 'https://comunigo.com/images/'
    ];
} else {
    // Sube un nivel respecto a c:\Users\PC\Desktop\backend_comunigo\config
    // c:\Users\PC\Desktop\images\
    return [
        'upload_dir' => __DIR__ . '/../../images/', 
        'public_url' => 'http://localhost/images/'
    ];
}
