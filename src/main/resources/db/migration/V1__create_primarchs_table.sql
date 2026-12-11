CREATE TABLE primarchs
(
    id       UUID PRIMARY KEY,
    name     VARCHAR(255) NOT NULL,
    is_loyal BOOLEAN      NOT NULL
);

INSERT INTO primarchs (id, name, is_loyal)
VALUES ('0b5c7a2e-1f4d-4c8a-9e6b-3d1a2f5c7e90', 'Lion El''Jonson', TRUE),
       ('1c6d8b3f-2a5e-4d9b-8f7c-4e2b3a6d8f01', 'Jaghatai Khan', TRUE),
       ('2d7e9c4a-3b6f-4e0c-9a8d-5f3c4b7e9a12', 'Leman Russ', TRUE),
       ('3e8f0d5b-4c7a-4f1d-8b9e-6a4d5c8f0b23', 'Rogal Dorn', TRUE),
       ('4f9a1e6c-5d8b-4a2e-9c0f-7b5e6d9a1c34', 'Sanguinius', TRUE),
       ('5a0b2f7d-6e9c-4b3f-8d1a-8c6f7e0b2d45', 'Ferrus Manus', TRUE),
       ('6b1c3a8e-7f0d-4c4a-9e2b-9d7a8f1c3e56', 'Roboute Guilliman', TRUE),
       ('7c2d4b9f-8a1e-4d5b-8f3c-0e8b9a2d4f67', 'Vulkan', TRUE),
       ('8d3e5c0a-9b2f-4e6c-9a4d-1f9c0b3e5a78', 'Corvus Corax', TRUE),
       ('9e4f6d1b-0c3a-4f7d-8b5e-2a0d1c4f6b89', 'Fulgrim', FALSE),
       ('af5a7e2c-1d4b-4a8e-9c6f-3b1e2d5a7c9a', 'Perturabo', FALSE),
       ('b06b8f3d-2e5c-4b9f-8d7a-4c2f3e6b8dab', 'Konrad Curze', FALSE),
       ('c17c9a4e-3f6d-4c0a-9e8b-5d3a4f7c9ebc', 'Angron', FALSE),
       ('d28d0b5f-4a7e-4d1b-8f9c-6e4b5a8d0fcd', 'Mortarion', FALSE),
       ('e39e1c6a-5b8f-4e2c-9a0d-7f5c6b9e1ade', 'Magnus the Red', FALSE),
       ('f40f2d7b-6c9a-4f3d-8b1e-8a6d7c0f2bef', 'Horus Lupercal', FALSE),
       ('05103e8c-7d0b-4a4e-9c2f-9b7e8d1a3cff', 'Lorgar Aurelian', FALSE),
       ('16214f9d-8e1c-4b5f-8d3a-0c8f9e2b4d10', 'Alpharius Omegon', FALSE);
