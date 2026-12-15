/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo;

import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringValidador;
import com.super_bits.modulosSB.SBCore.modulos.geradorCodigo.model.EstruturaCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.UtilCRCReflexaoCaminhoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.MapaObjetosProjetoAtual;
import com.super_bits.modulosSB.SBCore.modulos.objetos.registro.EntidadeSimples;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *
 * Base de um caminho de campo (ex: Cliente.localizacao.bairro), com toda a
 * lógica que depende apenas da String do caminho.
 *
 * A lógica que depende da estrutura do campo (Field via reflexão, ou um
 * atributo desenhado no projeto) fica nas implementações:
 *
 * @see CaminhoCampoReflexao
 *
 * @author desenvolvedor
 */
public abstract class CaminhoCampoBase extends EntidadeSimples implements ItfCaminhoCampo {

    @InfoCampo(tipo = FabTipoAtributoObjeto.ID)
    protected Long id;
    protected final List<String> partesCaminho = new ArrayList<>();
    @InfoCampo(tipo = FabTipoAtributoObjeto.NOME)
    protected String caminhoComleto;

    protected boolean umCampoListavel;
    protected boolean umaEntidade;

    protected boolean umCampoVinculado = false;

    protected TIPO_ORIGEM_VALOR_CAMPO tipoRegistro;

    @Override
    public abstract Field getCampoFieldReflection();

    /**
     *
     *
     * @return O tipo do campo caso seja uma
     */
    @Override
    public abstract Class getTipoCampo();

    @Override
    public abstract boolean isUmTipoComOutrasPropriedades();

    @Override
    public String getLabelDoCampo() {

        return getLabel();
    }

    @Override
    public void defineNomeCompleto(String pCaminho, Class pClasse) {
        if (UtilCRCReflexaoCaminhoCampo.isUmCampoSeparador(pCaminho)) {
            caminhoComleto = pCaminho;
            return;
        }
        if (UtilCRCStringValidador.isPrimeiraLetraMaiusculaSegundaMinuscula(pCaminho)) {
            caminhoComleto = pCaminho;
        } else {
            if (pClasse == null) {
                throw new UnsupportedOperationException("impossícel determinar o caminho completo pela string, sem enviar a classe como parametro");
            }
            caminhoComleto = pClasse.getSimpleName() + "." + pCaminho;

        }

    }

    @Override
    public void defineNomeCompleto(String pCaminho) {

        if (UtilCRCReflexaoCaminhoCampo.isUmCampoSeparador(pCaminho)) {
            caminhoComleto = pCaminho;
            return;
        }

        if (UtilCRCStringValidador.isPrimeiraLetraMaiusculaSegundaMinuscula(pCaminho)) {
            caminhoComleto = pCaminho;
        } else {

            throw new UnsupportedOperationException("impossível determinar o caminho completo pela string, sem enviar a classe como parametro");
        }

    }

    protected void makePartesCaminho() {

        if (caminhoComleto == null) {
            throw new UnsupportedOperationException("Impossivel criar o caminho, antes de definir as partes do caminho");
        }
        if (caminhoComleto.isEmpty()) {
            throw new UnsupportedOperationException("Impossivel criar o caminho, antes de definir as partes do caminho");

        }

        String[] partes = caminhoComleto.split("\\.");
        partesCaminho.clear();
        partesCaminho.addAll(Arrays.asList(partes));

    }

    protected void makeCaminhoCompleto() {

        if (caminhoComleto == null) {
            throw new UnsupportedOperationException("Impossivel criar as partes do caminho, antes de definir o caminho completo");
        }
        if (caminhoComleto.isEmpty()) {
            throw new UnsupportedOperationException("Impossivel criar as partes do caminho, antes de definir o caminho completo");

        }

        String[] partes = caminhoComleto.split("\\.");
        partesCaminho.clear();
        partesCaminho.addAll(Arrays.asList(partes));

    }

    /**
     *
     * Adiciona uma parte do caminho para o campo caminho.add(Parate)
     *
     * @param pParteCaminho
     */
    @Override
    public void addParteCaminho(String pParteCaminho) {
        partesCaminho.add(pParteCaminho);
    }

    /**
     *
     * @return O caminho em formato de uma string, exemplo:
     * usuario.localizacao.bairro
     */
    @Override
    public String getCaminhoCompletoString() {
        return caminhoComleto;
    }

    @Override
    public String getCaminhoSemNomeClasse() {
        int i = 0;
        String caminhoParcial = "";
        for (String parte : getCaminhoCompletoString().split("\\.")) {

            if (i > 0) {
                if (i > 1) {
                    caminhoParcial += "." + parte;
                } else {
                    caminhoParcial += parte;
                }
            }
            i++;

        }
        return caminhoParcial;
    }

    @Override
    public String getPrimeiroCaminhoSemNomeClasse() {
        int i = 0;
        String caminhoParcial = "";
        for (String parte : getCaminhoCompletoString().split("\\.")) {

            if (i > 0) {

                return parte;

            }
            i++;

        }
        return caminhoParcial;
    }

    @Override
    public List<String> getPartesCaminho() {
        return partesCaminho;
    }

    @Override
    public String toString() {
        return getCaminhoCompletoString();
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long pID) {
        this.id = pID;
    }

    @Override
    public boolean isUmCampoSeparador() {
        return UtilCRCReflexaoCaminhoCampo.isUmCampoSeparador(caminhoComleto);
    }

    @Override
    public boolean temUmTipoComOutrasPropriedades() {

        return caminhoComleto.split("\\.").length > 2;

    }

    @Override
    public boolean isUmCampoListavel() {
        return umCampoListavel;
    }

    /**
     * Verifica se o campo é um campo com outras propriedades, podendo ser ou
     * não uma lista
     *
     * @return True quando o campo conter propriedades e for persistivel
     */
    @Override
    public boolean isUmaEntidade() {
        return umaEntidade;
    }

    @Override
    public boolean isUmCampoVinculado() {
        return umCampoVinculado;
    }

    @Override
    public String getUltimoNome() {
        return partesCaminho.get(partesCaminho.size() - 1);
    }

    @Override
    public List<String> getTodosCaminhosPossiveis() {
        List<String> caminhosPossiveis = new ArrayList();
        String novoCaminho = "";
        for (String parte : partesCaminho) {
            if (!novoCaminho.isEmpty()) {
                novoCaminho += "." + parte;
            } else {
                novoCaminho = parte;
            }

            caminhosPossiveis.add(novoCaminho);

        }
        return caminhosPossiveis;

    }

    @Override
    public List<String> getTodosCaminhosPossiveisSemUltimoParametro() {
        List<String> caminhosPossiveis = new ArrayList();
        String novoCaminho = "";
        int i = 0;
        for (String parte : partesCaminho) {
            if (!novoCaminho.isEmpty()) {
                novoCaminho += "." + parte;
            } else {
                novoCaminho = parte;
            }
            if (i < partesCaminho.size() - 1) {
                caminhosPossiveis.add(novoCaminho);
            }
            i++;
        }
        return caminhosPossiveis;

    }

    @Override
    public List<String> getTodasListas() {
        List<String> caminhosComLista = new ArrayList();
        return caminhosComLista;
    }

    @Override
    public String getLabel() {

        EstruturaCampo estrutura = MapaObjetosProjetoAtual.getEstruturaCampoPorCaminhoCompleto(getCaminhoComleto());
        if (estrutura == null) {
            return getCaminhoSemNomeClasse();
        }

        String label = estrutura.getLabel();

        if (label != null && !label.isEmpty()) {
            return label;
        }
        return getCaminhoSemNomeClasse();

    }

    @Override
    public TIPO_ORIGEM_VALOR_CAMPO getTipoRegistro() {
        return tipoRegistro;
    }

    @Override
    public String getCaminhoComleto() {
        return caminhoComleto;
    }

    @Override
    public void setCaminhoComleto(String caminhoComleto) {
        this.caminhoComleto = caminhoComleto;
    }

    @Override
    public String getCaminhoApenasClasseInicial() {
        return getPartesCaminho().get(0);
    }

    public String getCaminhoRelativoItemSublista() {
        try {
            String caminhoRelativo = caminhoComleto;
            if (caminhoRelativo.endsWith("[]")) {
                caminhoRelativo = caminhoRelativo.substring(0, caminhoRelativo.length() - 2);
            }
            if (caminhoRelativo.contains("[]")) {
                return caminhoRelativo.substring(caminhoRelativo.lastIndexOf("]") + 2);
            } else {
                return getCaminhoSemNomeClasse();
            }
        } catch (Throwable t) {
            return getCaminhoSemNomeClasse();
        }

    }

    @Override
    public String getNomePrimeiroAtributo() {
        String nomePrimeiroAtributo = getPrimeiroCaminhoSemNomeClasse();
        nomePrimeiroAtributo = nomePrimeiroAtributo.replace("[]", "");
        return nomePrimeiroAtributo;
    }

    @Override
    public CaminhoCampoReflexao getComoCaminhoCampoReflexao() {
        return (CaminhoCampoReflexao) this;
    }

}
