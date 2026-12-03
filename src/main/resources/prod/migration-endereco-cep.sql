-- Execute uma vez antes de iniciar a versão que passa a armazenar o CEP dentro de endereco.
-- A migração preserva os CEPs existentes no texto e, depois, remove as colunas duplicadas.
BEGIN;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM funcionarios
        WHERE cep IS NULL OR cep !~ '^([0-9]{8}|[0-9]{5}-[0-9]{3})$'
    ) THEN
        RAISE EXCEPTION 'Há funcionário com CEP ausente ou inválido; corrija os dados antes da migração.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM responsaveis
        WHERE cep IS NULL OR cep !~ '^([0-9]{8}|[0-9]{5}-[0-9]{3})$'
    ) THEN
        RAISE EXCEPTION 'Há responsável com CEP ausente ou inválido; corrija os dados antes da migração.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM acolhidos
        WHERE NOT morador_rua AND (endereco IS NULL OR cep IS NULL OR cep !~ '^([0-9]{8}|[0-9]{5}-[0-9]{3})$')
    ) THEN
        RAISE EXCEPTION 'Há acolhido com moradia fixa e endereço ou CEP ausente/inválido; corrija os dados antes da migração.';
    END IF;
END;
$$;

UPDATE funcionarios
SET endereco = endereco || ' - CEP: ' || regexp_replace(cep, '[^0-9]', '', 'g')
WHERE endereco NOT LIKE '% - CEP: %';

UPDATE responsaveis
SET endereco = endereco || ' - CEP: ' || regexp_replace(cep, '[^0-9]', '', 'g')
WHERE endereco NOT LIKE '% - CEP: %';

UPDATE acolhidos
SET endereco = endereco || ' - CEP: ' || regexp_replace(cep, '[^0-9]', '', 'g')
WHERE endereco IS NOT NULL AND cep IS NOT NULL AND endereco NOT LIKE '% - CEP: %';

ALTER TABLE funcionarios DROP COLUMN IF EXISTS cep;
ALTER TABLE responsaveis DROP COLUMN IF EXISTS cep;
ALTER TABLE acolhidos DROP COLUMN IF EXISTS cep;

COMMIT;
