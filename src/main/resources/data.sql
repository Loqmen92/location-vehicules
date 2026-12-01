-- Jeu de données de démonstration (rechargé à chaque démarrage : ddl-auto = create-drop)
INSERT INTO client (nom, email, numero_permis) VALUES
    ('Ana Martin', 'ana.martin@mail.fr', 'P-123456'),
    ('Bruno Petit', 'bruno.petit@mail.fr', 'P-654321');

INSERT INTO vehicule (immatriculation, marque, modele, categorie, kilometrage, statut) VALUES
    ('AB-123-CD', 'Renault', 'Clio', 'CITADINE', 15000, 'DISPONIBLE'),
    ('EF-456-GH', 'Peugeot', '508', 'BERLINE', 42000, 'DISPONIBLE'),
    ('IJ-789-KL', 'Renault', 'Master', 'UTILITAIRE', 88000, 'HORS_SERVICE');
