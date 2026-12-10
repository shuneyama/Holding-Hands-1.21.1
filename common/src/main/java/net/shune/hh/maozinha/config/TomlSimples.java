package net.shune.hh.maozinha.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.function.Supplier;

public final class TomlSimples {

    private TomlSimples() {
    }

    public static String escrever(Object config) {
        StringBuilder soltos = new StringBuilder();
        StringBuilder secoes = new StringBuilder();
        try {
            for (Field campo : config.getClass().getFields()) {
                if (Modifier.isStatic(campo.getModifiers())) continue;
                if (ehValor(campo.getType())) {
                    linha(soltos, campo, config);
                    soltos.append('\n');
                    continue;
                }
                Object secao = campo.get(config);
                secoes.append('\n');
                descrever(secoes, campo);
                secoes.append('[').append(campo.getName()).append("]\n");
                for (Field interno : secao.getClass().getFields()) {
                    secoes.append('\n');
                    linha(secoes, interno, secao);
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        return soltos.append(secoes).toString().stripLeading();
    }

    public static <T> T ler(String texto, Supplier<T> padrao) {
        T config = padrao.get();
        Object secao = config;
        int numero = 0;
        for (String bruta : texto.split("\n")) {
            numero++;
            int comentario = bruta.indexOf('#');
            String linha = (comentario >= 0 ? bruta.substring(0, comentario) : bruta).replace("﻿", "").strip();
            if (linha.isEmpty()) continue;

            if (linha.startsWith("[") && linha.endsWith("]")) {
                secao = secao(config, linha.substring(1, linha.length() - 1).strip());
                continue;
            }

            int igual = linha.indexOf('=');
            if (igual < 0) throw new IllegalArgumentException("Linha " + numero + " invalida: " + linha);
            if (secao != null) definir(secao, linha.substring(0, igual).strip(), linha.substring(igual + 1).strip(), numero);
        }
        return config;
    }

    private static boolean ehValor(Class<?> tipo) {
        return tipo.isPrimitive();
    }

    private static void linha(StringBuilder destino, Field campo, Object dono) throws IllegalAccessException {
        descrever(destino, campo);
        destino.append(campo.getName()).append(" = ").append(campo.get(dono)).append('\n');
    }

    private static void descrever(StringBuilder destino, Field campo) {
        Descricao descricao = campo.getAnnotation(Descricao.class);
        if (descricao != null) destino.append("# ").append(descricao.value()).append('\n');
    }

    private static Object secao(Object config, String nome) {
        try {
            Field campo = config.getClass().getField(nome);
            return ehValor(campo.getType()) ? null : campo.get(config);
        } catch (NoSuchFieldException e) {
            return null;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void definir(Object dono, String chave, String valor, int numero) {
        try {
            Field campo = dono.getClass().getField(chave);
            Class<?> tipo = campo.getType();
            if (tipo == boolean.class) {
                if (!valor.equals("true") && !valor.equals("false")) {
                    throw new IllegalArgumentException("Linha " + numero + ": " + chave + " deve ser true ou false");
                }
                campo.setBoolean(dono, valor.equals("true"));
            } else if (ehValor(tipo)) {
                double lido = Double.parseDouble(valor.replace("_", ""));
                if (!Double.isFinite(lido)) throw new IllegalArgumentException("Linha " + numero + ": " + chave + " invalido");
                if (tipo == int.class) campo.setInt(dono, (int) Math.round(lido));
                else if (tipo == float.class) campo.setFloat(dono, (float) lido);
                else campo.setDouble(dono, lido);
            }
        } catch (NoSuchFieldException ignorado) {
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
