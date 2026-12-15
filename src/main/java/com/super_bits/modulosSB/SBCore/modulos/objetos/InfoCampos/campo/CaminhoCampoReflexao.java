/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo;

import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroCaminhoCampoNaoExiste;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.UtilCRCReflexaoCaminhoCampo;
import static com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.UtilCRCReflexaoCaminhoCampo.getFieldByNomeCompletoCaminho;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import javax.persistence.ManyToOne;

/**
 *
 * Caminho de campo de uma classe Java, as informações do campo são obtidas
 * via reflexão (Field)
 *
 * @author desenvolvedor
 */
public final class CaminhoCampoReflexao extends CaminhoCampoBase {

    private CaminhoCampoReflexao campoListaPaiDocampoFilho;

    /**
     *
     * @param pCaminho Caminho para encontrar o Campo, separado por . exemplo:
     * usuario.localizacao.bairro
     */
    public CaminhoCampoReflexao(String pCaminho) {
        try {
            //setCaminho(pCaminho);
            defineNomeCompleto(pCaminho);

            configuraInformacoesBasicasDoCampoPorReflexao(validaCampo(null));
            makePartesCaminho();
            id = (long) caminhoComleto.hashCode();
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Ocorreu um erro criando o campo" + pCaminho, t);
            throw new UnsupportedOperationException("Não foi possível executar o contructor para o caminhoCampoReflexão, utilizando o paramentro" + pCaminho);
        }
    }

    public CaminhoCampoReflexao(Field pCampo) throws ErroCaminhoCampoNaoExiste {

        this(pCampo.getName(), pCampo.getDeclaringClass());

    }

    public CaminhoCampoReflexao(String pCaminho, Class pClasse) throws ErroCaminhoCampoNaoExiste {
        //setCaminho(pCaminho);

        if (pCaminho == null && pClasse == null) {
            throw new ErroCaminhoCampoNaoExiste("Classe nula", "Caminho nulo");
        }

        if (pCaminho == null) {
            throw new ErroCaminhoCampoNaoExiste(pClasse, "Caminho nulo");
        }
        if (pClasse == null) {
            throw new ErroCaminhoCampoNaoExiste("Classe Nula", pCaminho);
        }
        defineNomeCompleto(pCaminho, pClasse);
        configuraInformacoesBasicasDoCampoPorReflexao(validaCampo(pClasse));
        makePartesCaminho();
        id = (long) caminhoComleto.hashCode();

    }

    public CaminhoCampoReflexao(FabTipoAtributoObjeto pTipoAtributo, Class pClasse) throws ErroCaminhoCampoNaoExiste {
        //setCaminho(pCaminho);

        this(UtilCRCReflexaoCaminhoCampo.getNomeCampobyTipoCampo(pClasse, pTipoAtributo), pClasse);

    }

    /**
     *
     * @param pPartesCaminho
     * @throws
     * com.super_bits.modulosSB.SBCore.modulos.TratamentoDeErros.ErroCaminhoCampoNaoExiste
     */
    public CaminhoCampoReflexao(List<String> pPartesCaminho) throws ErroCaminhoCampoNaoExiste {
        partesCaminho.addAll(pPartesCaminho);
        makeCaminhoCompleto();
        defineNomeCompleto(caminhoComleto);
        configuraInformacoesBasicasDoCampoPorReflexao(validaCampo(null));
        id = (long) caminhoComleto.hashCode();

    }

    private Field validaCampo(Class pClasse) throws ErroCaminhoCampoNaoExiste {
        if (UtilCRCReflexaoCaminhoCampo.isUmCampoSeparador(caminhoComleto)) {
            return null;
        }
        Field campo = null;

        if (pClasse == null) {
            campo = getFieldByNomeCompletoCaminho(caminhoComleto);
        } else {
            campo = UtilCRCReflexaoCaminhoCampo.getFieldByNomeCompletoCaminhoEClasse(caminhoComleto, pClasse);
        }

        if (campo == null) {
            if (pClasse != null) {
                throw new ErroCaminhoCampoNaoExiste(pClasse, caminhoComleto);
            } else {
                throw new ErroCaminhoCampoNaoExiste(caminhoComleto, caminhoComleto);
            }
        }
        return campo;

    }

    private void configuraInformacoesBasicasDoCampoPorReflexao(Field pField) throws ErroCaminhoCampoNaoExiste {

        if (UtilCRCReflexaoCaminhoCampo.isUmCampoSeparador(caminhoComleto)) {
            return;
        }

        umCampoVinculado = UtilCRCReflexaoCaminhoCampo.getFieldByNomeCompletoCaminho(caminhoComleto) != null;

        if (umCampoVinculado) {

            if (pField.getType().getSimpleName().equals("List")) {
                umCampoListavel = true;
                umaEntidade = true;
                if (UtilCRCReflexaoCaminhoCampo.isUmaStringNomeadaComoLista(caminhoComleto)) {

                } else {
                    caminhoComleto += "[]";
                    makePartesCaminho();
                }
                // verifica se a referencia é de uma lista, ou sobre um valor específico da lista
                //ex: Entidade.sublista[] ou Entidade.subLista[0]
                tipoRegistro = UtilCRCReflexaoCaminhoCampo.getTipoCampoLista(caminhoComleto);
            }

            if (pField.isAnnotationPresent(ManyToOne.class)) {
                umaEntidade = true;
                tipoRegistro = TIPO_ORIGEM_VALOR_CAMPO.VALOR_COM_LISTA;
            } else {
                try {
                    InfoCampo anotacaoCampo = pField.getAnnotation(InfoCampo.class);
                    tipoRegistro = anotacaoCampo.tipo().getTipoOrigemPadrao();
                } catch (Throwable t) {
                    tipoRegistro = TIPO_ORIGEM_VALOR_CAMPO.VALOR_LIVRE;
                }
            }

        } else {

            throw new ErroCaminhoCampoNaoExiste(caminhoComleto, caminhoComleto);

        }
    }

    @Override
    public Field getCampoFieldReflection() {
        try {
            return UtilCRCReflexaoCaminhoCampo.getFieldByNomeCompletoCaminho(caminhoComleto);
        } catch (ErroCaminhoCampoNaoExiste e) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro obtendo Field do Campo" + caminhoComleto, e);
            return null;
        }
    }

    @Override
    public CaminhoCampoReflexao getComoCaminhoCampoReflexao() {
        return this;
    }

    @Override
    public boolean isUmTipoComOutrasPropriedades() {
        return getTipoCampo().isAnnotationPresent(InfoObjetoSB.class);
    }

    /**
     *
     *
     * @return O tipo do campo caso seja uma
     */
    @Override
    public Class getTipoCampo() {
        try {
            Field campoFieldReflection = UtilCRCReflexaoCaminhoCampo.getFieldByNomeCompletoCaminho(caminhoComleto);
            if (umCampoListavel) {

                ParameterizedType genericoTipo = (ParameterizedType) campoFieldReflection.getGenericType();
                Class tipoDaLista = (Class<?>) genericoTipo.getActualTypeArguments()[0];

                return tipoDaLista;
            } else {
                return campoFieldReflection.getType();
            }
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro obtendo tipo do campo" + caminhoComleto, t);
            return null;
        }
    }

}
