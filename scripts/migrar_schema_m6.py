"""Migração de esquema KE-M6: adiciona tipo_conteudo e atualizado_em à tabela fonte_chunk."""
import argparse
import sys

import psycopg

DDL = [
    "ALTER TABLE fonte_chunk ADD COLUMN IF NOT EXISTS tipo_conteudo VARCHAR(20)",
    "ALTER TABLE fonte_chunk ADD COLUMN IF NOT EXISTS atualizado_em TIMESTAMP WITH TIME ZONE",
    "CREATE INDEX IF NOT EXISTS idx_fonte_chunk_tipo ON fonte_chunk (tipo_conteudo)",
    "CREATE INDEX IF NOT EXISTS idx_fonte_chunk_atualizado ON fonte_chunk (atualizado_em)",
]


def migrar(dsn: str, dry_run: bool = False) -> None:
    with psycopg.connect(dsn) as conn:
        for stmt in DDL:
            print(f"{'[DRY] ' if dry_run else ''}{stmt}")
            if not dry_run:
                conn.execute(stmt)
        if not dry_run:
            conn.commit()
            print("Migração concluída.")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dsn", required=True, help="PostgreSQL DSN")
    parser.add_argument("--dry-run", action="store_true", help="Exibe DDL sem executar")
    args = parser.parse_args()
    try:
        migrar(args.dsn, args.dry_run)
    except Exception as e:
        print(f"ERRO: {e}", file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()
