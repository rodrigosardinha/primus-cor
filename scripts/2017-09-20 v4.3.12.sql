ALTER TABLE `Usuario` ADD `grupoDePermissoes_id` BIGINT(20) NULL DEFAULT NULL AFTER `preferencias`;

ALTER TABLE `Usuario` ADD INDEX `FK5B4D8B0E152AF9F0` (`grupoDePermissoes_id`) USING BTREE;

UPDATE `Usuario` SET grupoDePermissoes_id = perfil_id;

ALTER TABLE `Usuario` DROP FOREIGN KEY Usuario_ibfk_1;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE GrupoDePermissoes;

DROP TABLE Perfil;

DROP TABLE Perfil_Funcionalidade;

SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO GrupoDePermissoes (`id`, `nome`, `tipoGrupoPermissao`) VALUES
(1, 'ADMINISTRADOR', 'SISTEMA'),
(2, 'OPERADOR', 'SISTEMA'),
(3, 'OBSERVADOR', 'SISTEMA'),
(4, 'COORDENADOR', 'SISTEMA'),
(5, 'WORKSPACE_ADMIN', 'WORKSPACE');