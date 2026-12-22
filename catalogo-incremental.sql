-- Adiciona categorias e equipamentos demonstrativos sem apagar dados.
-- Idempotente: categorias usam slug único e equipamentos usam modelo único.
USE wattron;

INSERT INTO categorias (nome, slug, descricao) VALUES
 ('Geração de energia','geracao-de-energia','Geradores para alimentação elétrica temporária em obras e operações industriais.'),
 ('Compactação','compactacao','Equipamentos para compactar solo e pavimentos em diferentes frentes de obra.')
ON DUPLICATE KEY UPDATE descricao=VALUES(descricao);

UPDATE equipamentos SET imagem_url='/images/equipamentos/escavadeira-hidraulica.png' WHERE modelo='EX-200' AND (imagem_url IS NULL OR imagem_url='');
UPDATE equipamentos SET imagem_url='/images/equipamentos/perfuratriz-industrial.png' WHERE modelo='PF-80' AND (imagem_url IS NULL OR imagem_url='');
UPDATE equipamentos SET imagem_url='/images/equipamentos/prensa-hidraulica.png' WHERE modelo='PH-60' AND (imagem_url IS NULL OR imagem_url='');
UPDATE equipamentos SET imagem_url='/images/equipamentos/pa-carregadeira.png' WHERE modelo='PC-180' AND (imagem_url IS NULL OR imagem_url='');
UPDATE equipamentos SET imagem_url='/images/equipamentos/trator-esteiras.png' WHERE modelo='TE-140' AND (imagem_url IS NULL OR imagem_url='');

INSERT INTO equipamentos (categoria_id,nome,marca,modelo,descricao,valor_diaria,quantidade_total)
SELECT c.id,p.nome,'Wattron Demo',p.modelo,p.descricao,p.preco,p.qtd FROM categorias c JOIN (
 SELECT 'terraplanagem' slug,'Retroescavadeira' nome,'RT-90' modelo,'Retroescavadeira demonstrativa com caçamba frontal e braço traseiro para valas, carregamento e serviços urbanos.' descricao,780.00 preco,3 qtd UNION ALL
 SELECT 'terraplanagem','Pá carregadeira','PC-180','Pá carregadeira articulada para movimentação de agregados, alimentação de britadores e limpeza de pátios.',1020.00,2 UNION ALL
 SELECT 'terraplanagem','Trator de esteiras','TE-140','Trator de esteiras com lâmina frontal para nivelamento, abertura de acessos e empurramento de solo.',1180.00,2 UNION ALL
 SELECT 'movimentacao-de-cargas','Empilhadeira a combustão','EC-30','Empilhadeira contrabalançada para carga e descarga em áreas externas e pátios industriais.',390.00,4 UNION ALL
 SELECT 'movimentacao-de-cargas','Plataforma elevatória','PE-12','Plataforma articulada para acesso de equipes a pontos elevados em instalações e manutenção.',540.00,2 UNION ALL
 SELECT 'movimentacao-de-cargas','Transpaleteira elétrica','TP-20','Transpaleteira elétrica compacta para deslocamento horizontal de paletes em armazéns.',185.00,5 UNION ALL
 SELECT 'perfuracao','Martelete demolidor','MD-45','Martelete eletropneumático de alta energia para demolição localizada de concreto e alvenaria.',145.00,6 UNION ALL
 SELECT 'perfuracao','Perfurador de solo','PS-52','Perfurador portátil para furos de fundação, cercamento e instalação de postes em solo.',95.00,4 UNION ALL
 SELECT 'geracao-de-energia','Gerador a diesel','GD-75','Grupo gerador silenciado para alimentação temporária de ferramentas, iluminação e estruturas de obra.',460.00,3 UNION ALL
 SELECT 'geracao-de-energia','Gerador portátil','GP-08','Gerador portátil para cargas leves, apoio de campo e operações em locais sem rede elétrica.',110.00,5 UNION ALL
 SELECT 'equipamentos-industriais','Máquina de solda','MS-350','Fonte inversora trifásica para soldagem industrial com ajuste de corrente e ciclo de trabalho demonstrativo.',130.00,4 UNION ALL
 SELECT 'compactacao','Rolo compactador','RC-12','Rolo vibratório tandem para compactação de camadas de base, estacionamentos e vias de acesso.',620.00,2 UNION ALL
 SELECT 'compactacao','Placa vibratória','PV-90','Placa reversível para compactação de valas, calçadas e áreas confinadas com controle de deslocamento.',160.00,5
) p ON c.slug=p.slug
WHERE NOT EXISTS (SELECT 1 FROM equipamentos e WHERE e.modelo=p.modelo);

UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('motor','Diesel demonstrativo','potencia','150 hp','profundidade','6,0 m') WHERE modelo='EX-200' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('capacidade','2,5 t','altura_mastro','4,5 m','energia','Elétrica') WHERE modelo='EM-25' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('vazao','30 m³/min','pressao','8 bar','reservatorio','500 L') WHERE modelo='CI-30' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('forca','60 tf','curso','500 mm','acionamento','Hidráulico') WHERE modelo='PH-60' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('profundidade','80 m','diametro','150 mm','montagem','Esteiras') WHERE modelo='PF-80' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('caçamba','1,0 m³','profundidade','4,2 m','tracao','4x4') WHERE modelo='RT-90' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('caçamba','2,8 m³','carga_operacional','3,0 t','motor','Diesel') WHERE modelo='PC-180' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('potencia','140 hp','largura_lamina','3,2 m','esteiras','Baixa pressão') WHERE modelo='TE-140' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('capacidade','3,0 t','altura_elevacao','4,0 m','combustivel','GLP') WHERE modelo='EC-30' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('altura_trabalho','12 m','alcance_horizontal','6,5 m','tipo','Articulada') WHERE modelo='PE-12' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('capacidade','2,0 t','bateria','24 V','largura_garfos','680 mm') WHERE modelo='TP-20' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('energia_impacto','45 J','potencia','1.700 W','tensao','220 V') WHERE modelo='MD-45' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('motor','52 cc','diametro_maximo','300 mm','partida','Manual') WHERE modelo='PS-52' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('potencia','75 kVA','tanque','180 L','tensao','220/380 V') WHERE modelo='GD-75' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('potencia','8 kVA','tanque','15 L','tensao','220 V') WHERE modelo='GP-08' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('corrente','350 A','ciclo_trabalho','60%','alimentacao','Trifásica') WHERE modelo='MS-350' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('largura','1.200 mm','peso','1,2 t','vibracao','Dupla frequência') WHERE modelo='RC-12' AND especificacoes_json IS NULL;
UPDATE equipamentos SET especificacoes_json=JSON_OBJECT('forca_centrifuga','90 kN','peso','90 kg','placa','Reversível') WHERE modelo='PV-90' AND especificacoes_json IS NULL;
