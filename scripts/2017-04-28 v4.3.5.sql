CREATE TABLE `arquivos_atividade_workspace_link` (
  `atividade_id` bigint(20) NOT NULL,
  `arquivo_id` bigint(20) NOT NULL,
  PRIMARY KEY (`atividade_id`,`arquivo_id`),
  KEY `FK7F56A25514313C6B` (`arquivo_id`),
  KEY `FK7F56A2554303B5EB` (`atividade_id`),
  CONSTRAINT `FK7F56A2554303B5EB` FOREIGN KEY (`atividade_id`) REFERENCES `Atividade` (`id`),
  CONSTRAINT `FK7F56A25514313C6B` FOREIGN KEY (`arquivo_id`) REFERENCES `Arquivo` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `arquivos_demanda_workspace_link` (
  `demanda_id` bigint(20) NOT NULL,
  `arquivo_id` bigint(20) NOT NULL,
  PRIMARY KEY (`demanda_id`,`arquivo_id`),
  KEY `FKFAD0AE4614313C6B` (`arquivo_id`),
  KEY `FKFAD0AE4637D91BCB` (`demanda_id`),
  CONSTRAINT `FKFAD0AE4637D91BCB` FOREIGN KEY (`demanda_id`) REFERENCES `Demanda` (`id`),
  CONSTRAINT `FKFAD0AE4614313C6B` FOREIGN KEY (`arquivo_id`) REFERENCES `Arquivo` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;
