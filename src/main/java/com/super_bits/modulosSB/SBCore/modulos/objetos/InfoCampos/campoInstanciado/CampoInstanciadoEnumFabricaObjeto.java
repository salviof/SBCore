/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado;

import com.super_bits.modulosSB.SBCore.ConfigGeral.CarameloCode;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCReflexao;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import com.super_bits.modulosSB.SBCore.modulos.fabrica.UtilCRCReflexaoFabrica;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.TipoAtributoObjetoSB;
import java.util.ArrayList;
import java.util.List;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimplesSomenteLeitura;
import com.super_bits.modulosSB.SBCore.modulos.fabrica.ComoFabrica;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeVinculadoAEnum;
import com.super_bits.modulosSB.SBCore.modulos.objetos.registro.EntidadeItemFabricaGenerico;

/**
 *
 * @author SalvioF
 */
public class CampoInstanciadoEnumFabricaObjeto implements ItfCampoInstanciadoEnumFabricaObjeto {

    private final Class classeEnumFab;

    private final ItfCampoInstanciado campoInstanciado;
    private List<Integer> listaOpcoesOrdinal;
    private List<String> listaOpcoesString;

    private List<ComoEntidadeSimplesSomenteLeitura> listaOpcoesObjeto;
    private List<ComoFabrica> listaFabricas;

    private ComoFabrica enumSelecionado;
    private ComoEntidadeSimplesSomenteLeitura beanSelecionado;
    private int ordinalSelecionado;
    private String stringSelecionada;

    protected ComoFabrica getFabricaByOrdinal(int pId) {
        return UtilCRCReflexaoFabrica.getFabricaPorOrdinal(classeEnumFab, pId);

    }

    protected ComoFabrica getFabricaByString(String pStr) {
        try {
            return (ComoFabrica) Enum.valueOf(classeEnumFab, pStr);
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro obtendo fabrica po string", t);
            return null;
        }

    }

    protected ComoFabrica getFabricaByObjeto(ComoEntidadeSimplesSomenteLeitura pEntidade) {
        try {
            if (pEntidade instanceof EntidadeItemFabricaGenerico) {
                return ((EntidadeItemFabricaGenerico) pEntidade).getFabrica();
            }
            return UtilCRCReflexaoFabrica.getEnumDoObjetoFabrica(classeEnumFab, beanSelecionado);
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro localizando Enum do objeto", t);
            return null;
        }

    }

    public CampoInstanciadoEnumFabricaObjeto(Class pClasseEnumFab, CampoInstanciadoGenerico pCampoInstanciado) {

        try {
            if (!UtilCRCReflexao.isInterfaceImplementadaNaClasse(pClasseEnumFab, ComoFabrica.class)) {
                throw new UnsupportedOperationException("A classe referente a fabrica enviada para construir um campo instanciado EnuimFabricaObjeto enviado, não implmenta" + ComoFabrica.class.getSimpleName());
            }
            if (pCampoInstanciado == null) {
                throw new UnsupportedOperationException("Campo instanciado referente não enviado em tentativa de extende-lo como um " + CampoInstanciadoEnumFabricaObjeto.class);
            }

            campoInstanciado = pCampoInstanciado;
            classeEnumFab = pClasseEnumFab;
            if (campoInstanciado.getValor() != null) {
                enumSelecionado = (ComoFabrica) campoInstanciado.getValor();
            }

        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro, o campoInstanciado não é do tipo enum Fabrica", t);
            throw new UnsupportedOperationException("Impossível criar cmapo enum fabrica Objeto");
        }

    }

    @Override
    public List<Integer> getListaOpcoesOrdinal() {
        if (listaOpcoesOrdinal == null) {
            listaOpcoesOrdinal = UtilCRCReflexaoFabrica.getListaIntegerDaFabrica(classeEnumFab);
        }
        return listaOpcoesOrdinal;
    }

    @Override
    public List<ComoEntidadeSimplesSomenteLeitura> getListaOpcoesObjeto() {
        try {
            if (getCampoInstanciado().getCaminhoListagem() != null && !getCampoInstanciado().getCaminhoListagem().isEmpty()) {
                try {
                    listaOpcoesObjeto = (List) getCampoInstanciado().getObjetoRaizDoAtributo().getCPinst(getCampoInstanciado().getCaminhoListagem()).getValor();
                } catch (Throwable t) {
                    CarameloCode.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha obtendo lista disponivel via " + getCampoInstanciado().getCaminhoListagem() + " em " + getCampoInstanciado().getObjetoRaizDoAtributo().getNomeDoObjeto(), t);
                }
            }

            if (listaOpcoesObjeto == null) {

                if (classeEnumFab.getSimpleName().equals(FabTipoAtributoObjeto.class.getSimpleName())) {
                    listaOpcoesObjeto = new ArrayList();
                    for (FabTipoAtributoObjeto tipoAtr : FabTipoAtributoObjeto.class.getEnumConstants()) {

                        listaOpcoesObjeto.add(new EntidadeItemFabricaGenerico(tipoAtr));
                    }
                } else {
                    listaOpcoesObjeto = UtilCRCReflexaoFabrica.getListaTodosRegistrosDaFabrica(classeEnumFab);
                }

            }
        } catch (Throwable t) {
            CarameloCode.RelatarErro(FabErro.SOLICITAR_REPARO, "FAlha listando opções do objeto", t);
            return new ArrayList<>();
        }
        return listaOpcoesObjeto;
    }

    @Override
    public ItfCampoInstanciado getCampoInstanciado() {
        return campoInstanciado;
    }

    @Override
    public List<String> getListaOpcoesString() {
        try {
            if (listaOpcoesString == null) {
                if (enumSelecionado.getClass().getSimpleName().equals(FabTipoAtributoObjeto.class.getSimpleName())) {
                    listaOpcoesString = new ArrayList();
                    for (FabTipoAtributoObjeto tipoAtr : FabTipoAtributoObjeto.class.getEnumConstants()) {

                        listaOpcoesString.add(tipoAtr.toString());
                    }
                } else {
                    listaOpcoesString = UtilCRCReflexaoFabrica.getListaStringsDaFabrica(classeEnumFab);
                }
            }
        } catch (Throwable t) {
            CarameloCode.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha litando itens de enum", t);
            return new ArrayList<>();
        }
        return listaOpcoesString;
    }

    @Override
    public ComoEntidadeSimplesSomenteLeitura getBeanSelecionado() {
        try {

            if (beanSelecionado != null) {
                return beanSelecionado;
            } else {
                Object valorEnum = getCampoInstanciado().getValor();
                if (valorEnum instanceof ComoFabrica) {
                    List<ComoEntidadeSimplesSomenteLeitura> lista = getListaOpcoesObjeto();
                    for (ComoEntidadeSimplesSomenteLeitura item : lista) {
                        if (item instanceof ComoEntidadeVinculadoAEnum) {
                            if (((ComoEntidadeVinculadoAEnum) item).getEnumVinculado() == valorEnum) {
                                beanSelecionado = item;
                                return item;
                            }
                        }
                        if (item instanceof TipoAtributoObjetoSB) {
                            return new TipoAtributoObjetoSB((FabTipoAtributoObjeto) enumSelecionado);
                        }
                    }
                }

            }
            if (enumSelecionado != null) {

                if (enumSelecionado.getClass().getSimpleName().equals(FabTipoAtributoObjeto.class.getSimpleName())) {
                    TipoAtributoObjetoSB tipoObj = new TipoAtributoObjetoSB((FabTipoAtributoObjeto) enumSelecionado);
                    beanSelecionado = tipoObj;
                } else {
                    beanSelecionado = (ComoEntidadeSimplesSomenteLeitura) enumSelecionado.getRegistro();
                }
            }

        } catch (Throwable t) {
            CarameloCode.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha localizando objeto por Enum", t);
            return null;
        }
        return beanSelecionado;
    }

    @Override
    public int getOrdinalSelecionado() {
        if (enumSelecionado != null) {
            ordinalSelecionado = ((Enum) enumSelecionado).ordinal();
        }
        return ordinalSelecionado;
    }

    @Override
    public String getStringSelecionada() {
        if (enumSelecionado != null) {
            stringSelecionada = ((Enum) enumSelecionado).toString();
        }
        return stringSelecionada;
    }

    @Override
    public void setStringSelecionada(String pStringSelecionada) {
        this.stringSelecionada = pStringSelecionada;
        if (pStringSelecionada == null) {
            enumSelecionado = null;
        } else {
            enumSelecionado = getFabricaByString(pStringSelecionada);
            if (enumSelecionado != null) {
                campoInstanciado.setValor(enumSelecionado);
            }
        }
    }

    @Override
    public void setOrdinalSelecionado(int ordinalSelecionado) {

        this.ordinalSelecionado = ordinalSelecionado;
        enumSelecionado = getFabricaByOrdinal(ordinalSelecionado);
        if (enumSelecionado != null) {
            campoInstanciado.setValor(enumSelecionado);
        }
    }

    @Override
    public void setBeanSelecionado(ComoEntidadeSimplesSomenteLeitura pBeanSelecionado) {
        if (pBeanSelecionado == null) {
            enumSelecionado = null;
        } else {
            this.beanSelecionado = pBeanSelecionado;
            enumSelecionado = getFabricaByObjeto(pBeanSelecionado);
            if (enumSelecionado != null) {
                campoInstanciado.setValor(enumSelecionado);
            }
        }

    }

    @Override
    public Class getClasseEnumFab() {
        return classeEnumFab;
    }

}
