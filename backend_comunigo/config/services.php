<?php

return [
    'openai_key' => $_ENV['OPENAI_API_KEY'] ?? '',
    'jwt_secret' => $_ENV['JWT_SECRET'] ?? 'default_secret_for_dev'
];
