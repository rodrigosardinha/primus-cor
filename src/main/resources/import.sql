/* ORGAO 
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Companhia de Engenharia de Tráfego', 'CET-RIO', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Companhia de Limpeza Urbana', 'COMLURB', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Empresa Municipal de Vigilância', 'GM', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Corpo de Bombeiros', 'BOMBEIROS', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Polícia Militar', 'PM', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Polícia Civil', 'Policia Civil', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Concessionária', 'Concessionária', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Empresa de Guindastes', 'Guindaste', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Instituto Estadual do Ambiente', 'INEA', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Light Serviços de Eletricidade S.A.', 'Light', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Companhia Municipal de Energia e Iluminação', 'RioLuz', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Secretaria Municipal de Saúde', 'SMS', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Secretaria Municipal de Assistência Social', 'SMAS', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Empresa de telefonia', 'Telefonia', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Secretaria Municipal de Defesa Civil', 'Defesa Civil', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'CEG Rio de Janeiro', 'CEG', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Companhia Estadual de Águas e Esgotos', 'CEDAE', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Centro Integrado de Comando e Controle', 'CICC', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Secretaria Municipal de Conservação', 'SECONSERVA', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Serviço terceirizado', 'Terceirizados', NULL);
INSERT INTO Orgao (contato, email, nome, sigla, telefone) VALUES (NULL, NULL, 'Rio Àguas', 'Rio Águas ', NULL); 

/* Local 

--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (1,'Forte de Copacabana',3, 'Instalacao');
--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (2,'Aterro do Flamengo',3, 'Instalacao');
--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (3,'Maracanã',2, 'Instalacao');
--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (4,'Maracanazinho',2, 'Instalacao');
--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (5,'Centro de Tiro',1,'Instalacao');
--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (6,'MOC',null,'Lotacao');
--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (7,'CICC',null,'Lotacao');
--INSERT INTO Local (id, descricao, cluster_id, FROM_CLASS) VALUES (8,'COR',null,'Lotacao'); 


/* Evento 

--INSERT INTO Evento(id, titulo, status, inicio, fim, instalacao_id) VALUES (1, 'Jogo de volei', 'ABERTO', '2015-08-03 12:00', null, 4);
--INSERT INTO Evento(id, titulo, status, inicio, fim, instalacao_id) VALUES (2, 'Final de tiro olímpico', 'ABERTO', '2015-08-03 10:00', null, 5);
--INSERT INTO Evento(id, titulo, status, inicio, fim, instalacao_id) VALUES (3, 'Triatlo', 'ABERTO', '2015-08-03 08:00', null, 1);
--INSERT INTO Evento(id, titulo, status, inicio, fim, instalacao_id) VALUES (4, 'Jogo de futebol', 'ABERTO', '2015-08-03 12:00', null, 3);

/* Atividade 

--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (1,'Limpar o local', '-03:00', 'AGUARDANDO', 2, 1);
--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (2,'Limpar o local', '02:00', 'AGUARDANDO', 2, 1);
--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (3,'Limpar o local', '-01:00', 'AGUARDANDO', 2, 1);
--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (4,'Limpar o local', '00:30', 'AGUARDANDO', 2, 1);
--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (5,'Limpar o local', '10:00', 'AGUARDANDO', 2, 2);
--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (6,'Limpar o local', '-06:00', 'AGUARDANDO', 2, 2);
--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (7,'Limpar o local', '02:00', 'AGUARDANDO', 2, 2);
--INSERT INTO Atividade(id, descricao, inicio, status, responsavel_id, evento_id) VALUES (8,'Limpar o local', '01:00', 'AGUARDANDO', 2, 2);

/* MacroAtividade

--INSERT INTO MacroAtividade(id, descricao) VALUES (1,'Limpeza');
--INSERT INTO MacroAtividade(id, descricao) VALUES (2,'Interdição de via');

/* TipoContato

--INSERT INTO TipoContato( descricao) VALUES ('MOPI');
--INSERT INTO TipoContato( descricao) VALUES ('Coordenador Olímpico');
--INSERT INTO TipoContato( descricao) VALUES ('Facilitador');
--INSERT INTO TipoContato( descricao) VALUES ('Coordenador Cidade');
--
--INSERT INTO Contato(`nome`,`orgao_id`,`tipo_id`,`ativo`) VALUES ("Contato Exemplo 1",1,3,1);
--INSERT INTO Contato(`nome`,`orgao_id`,`tipo_id`,`ativo`) VALUES ("Contato Exemplo 2",1,3,1);
--INSERT INTO Contato(`nome`,`orgao_id`,`tipo_id`,`ativo`) VALUES ("Contato Exemplo 3",1,3,1);
--INSERT INTO Contato(`nome`,`orgao_id`,`tipo_id`,`ativo`) VALUES ("Contato Exemplo 4",3,3,1);
--
--INSERT INTO Contato_telefones (`Contato_id`,`telefones`) VALUES (1,"000000000");
--INSERT INTO Contato_telefones (`Contato_id`,`telefones`) VALUES (1,"000000000");
--INSERT INTO Contato_telefones (`Contato_id`,`telefones`) VALUES (2,"000000000");
--INSERT INTO Contato_telefones (`Contato_id`,`telefones`) VALUES (3,"000000000");

/* Usuario */

-- Usuários de exemplo (seed). A senha é o hash MD5 da palavra "password";
-- troque por credenciais próprias antes de qualquer uso real.
insert into Usuario (id, nome,login,senha,ativo) values (1, 'Administrador','admin','E10ADC3949BA59ABBE56E057F20F883E',1);
insert into Usuario (id, nome,login,senha,ativo) values (2, 'Operador','operador','E10ADC3949BA59ABBE56E057F20F883E',1);


/* Regiao */

INSERT INTO Regiao (id, descricao) VALUES (1,'Deodoro');
INSERT INTO Regiao (id, descricao) VALUES (2,'Maracanã');
INSERT INTO Regiao (id, descricao) VALUES (3,'Copacabana');
INSERT INTO Regiao (id, descricao) VALUES (4,'Barra');

/* Workspace */

INSERT INTO Workspace (id, titulo) VALUES (1,'Olimpíadas 2016');