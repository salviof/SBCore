/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.SBCore.modulos.view;

import com.super_bits.modulosSB.SBCore.UtilGeral.MapaAcoesSistema;
import com.super_bits.modulosSB.SBCore.UtilGeral.MapaDeAcoes;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoFormulario;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.ItfAcaoGerenciarEntidade;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.permissoes.token.ItfTokenAcessoDinamico;
import com.super_bits.modulosSB.SBCore.modulos.fabrica.ComoFabricaAcoes;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.ItfEstruturaDeFormuario;
import java.util.ArrayList;
import java.util.List;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.ItfCampoExibicaoFormulario;
import com.super_bits.modulosSB.SBCore.modulos.view.fabricasCompVisual.componentes.FabCompVisualBotaoAcao;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.ItfTipoTela;
import com.super_bits.modulosSB.SBCore.modulos.view.telas.layout.ItfLayoutComponentesEmTela;

/**
 *
 * @author salvioF
 */
public class ServicoVisualizacaoSemVisualizacao extends ServicoVisualizacaoAbstrato {

    public ServicoVisualizacaoSemVisualizacao() {
        super(TIPOS_INTERFACES_COMUM_VISUALIZACAO.DESKTOP_SWING);
    }

    @Override
    public String getCaminhoXhtmlAcaoDoSistema(ItfAcaoFormulario pAcao) {
        throw new UnsupportedOperationException("Ainda não implementado"); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void visualizarFormularioGestao(ItfAcaoGerenciarEntidade acaoForm) {
        throw new UnsupportedOperationException("Ainda não implementado"); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public ServicoVisualizacaoAbstrato.TIPOS_INTERFACES_COMUM_VISUALIZACAO getTipoVisualizacao() {
        return TIPOS_INTERFACES_COMUM_VISUALIZACAO.DESKTOP_SWING;
    }

    @Override
    public String getCaminhoXhtmlItemCard(Class pEntidade) {

        return "/resources/visualizacao/" + pEntidade + "/" + pEntidade.getSimpleName() + ".xhtml";
    }

    @Override
    public String getCaminhoLocalPastaImagem() {
        return "/naoimplementado";
    }

    @Override
    public String getRemotoPastaResource() {
        return "http://sistemanaoImplementado.caramelocode.com.br";
    }

    @Override
    public String getCaminhoXhtmlItemCardLab(Class pEntidade) {
        return "/naoimplementado";
    }

    @Override
    public String getCaminhoXhtmlItemAlternativo(Class pEntidade, String nomeAlternativo) {
        return "/naoimplementado";
    }

    @Override
    public String getCaminhoXhtmlItemAlternativoLab(Class pEntidade, String nomeAlternativo) {
        return "/naoimplementado";
    }

    @Override
    public List<String> getTodasVisualizacoes(Class pEntidade) {
        return new ArrayList<>();
    }

    @Override
    public String getCaminhoPastaContainerLaboratorio(Class pEntidade) {
        return "/naoimplementado";
    }

    @Override
    public String getCaminhoPastaContainerPublicado(Class pEntidade) {
        return "/naoimplementado";
    }

    @Override
    public String buildCaminhoRelativoEntidadeSimples() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String buildCaminhoRelativoEntidadeSimplesNulo() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String buildCaminhoRelativoEntidadeNormal() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String buildCaminhoRelativoItemNulo() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getEndrLocalArquivoReferenciaNovoComponente() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public String getEndrRemotoFormulario(ComoFabricaAcoes pAcao, Object... paramentros) {
        return pAcao.getNomeUnico();
    }

    @Override
    public String getEndrRemotoFormulario(String pAcaoNomeUnico, Object... paramentros) {
        return getEndrRemotoFormulario(MapaAcoesSistema.getAcaoDoSistemaByNomeUnico(pAcaoNomeUnico).getEnumAcaoDoSistema(), paramentros);
    }

    @Override
    public String getEndrRemotoFormularioTokenAcesso(ItfTokenAcessoDinamico token) {
        return getEndrRemotoFormulario("FabAcaoPaginasDoSistema.PAGINA_NATIVA_TOKEN_DINAMICO_MB", token);
    }

    @Override
    public String getCaminhoWebAppDeveloper() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public ItfEstruturaDeFormuario getEstruturaFormulario(ComoAcaoDoSistema pAcaop) {
        return null;
    }

    @Override
    public ItfLayoutComponentesEmTela getLayout(List<ItfCampoExibicaoFormulario> campos, List<ComoAcaoDoSistema> pAcoes, FabCompVisualBotaoAcao pTipoBotao,
            ItfTipoTela pTipoTEla, String pIdentificadorLayout, boolean pexpremerSeNaoCouber) {
        return null;
    }

}
