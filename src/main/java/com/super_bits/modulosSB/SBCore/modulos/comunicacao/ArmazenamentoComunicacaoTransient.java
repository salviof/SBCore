/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.SBCore.modulos.comunicacao;

import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCListasObjeto;
import com.super_bits.modulosSB.SBCore.modulos.erpCore.ErpCarameloCore;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import com.super_bits.modulosSB.SBCore.modulos.servicosCore.ComoArmazenamentoComunicacao;
import java.util.Collections;

/**
 *
 * @author SalvioF
 */
public class ArmazenamentoComunicacaoTransient implements ComoArmazenamentoComunicacao {

    private final Map<String, ComoDialogo> comunicacoesAtivas = new HashMap<>();
    private final Map<String, ComoDialogoEntrePessoas> comunicacoesAguardantoRespostaUrToUsr = new HashMap<>();

    public ArmazenamentoComunicacaoTransient() {
        System.out.println("Armazenamento Comunicacao Transient");
    }

    protected Map<String, ComoDialogo> getComunicacoesAtivas() {

        return comunicacoesAtivas;
    }

    protected Map<String, ComoDialogoEntrePessoas> getComunicacoesEntreUsrAguardandoResposta() {
        return comunicacoesAguardantoRespostaUrToUsr;
    }

    @Override
    public boolean removerBloqueioDeTelaDoDialogo(String pCodigoSelo) {
        ComoDialogo dialogo = getDialogoAtivoByCodigoSelo(pCodigoSelo);
        if (dialogo != null) {

            if (dialogo.getCanais().contains(ERPTipoCanalComunicacao.INTRANET_BLOQUEIO_TELA)) {
                dialogo.getCanais().remove(ERPTipoCanalComunicacao.INTRANET_BLOQUEIO_TELA);
                return true;
            }
        }
        return false;
    }

    @Override
    public List<ComoDialogo> getDialogos(ComoUsuario pUsuario, ERPTipoCanalComunicacao pCanal) {
        List<ComoDialogo> dialogos = new ArrayList<>();
        if (pUsuario.getEmail() == null) {
            return new ArrayList<>();
        }
        comunicacoesAtivas.values().stream().filter(dlg
                -> (((pUsuario.getEmail() != null && pUsuario.getEmail().equals(dlg.getDestinatario().getUsuario().getEmail())) && (pCanal == null || dlg.getCanais().contains(pCanal))))
        ).forEach(dialogos::add);
        Collections.reverse(dialogos);
        return dialogos;
    }

    @Override
    public List<ComoDialogoEntrePessoas> getMensagemAguardandoMinhaResposta(ComoUsuario pUsuario, ERPTipoCanalComunicacao pCanal) {
        List<ComoDialogoEntrePessoas> dialogos = new ArrayList<>();
        if (pUsuario.getEmail() == null) {
            return new ArrayList<>();
        }
        comunicacoesAguardantoRespostaUrToUsr.values().stream().filter(dlg -> pUsuario.getEmail().equals(dlg.getDestinatario().getUsuario().getEmail())).forEach(dialogos::add);
        return dialogos;
    }

    @Override
    public List<ComoDialogoEntrePessoas> getMensagemAguardandoRespostaDeOutra(ComoUsuario pUsuario, ERPTipoCanalComunicacao pCanal) {
        List<ComoDialogoEntrePessoas> dialogos = new ArrayList<>();
        if (pUsuario.getEmail() == null) {
            return new ArrayList<>();
        }
        comunicacoesAguardantoRespostaUrToUsr.values().stream().filter(dlg -> pUsuario.getEmail().equals(dlg.getComoDialogoEntrePesoas().getUsuarioRemetente().getEmail())).forEach(dialogos::add);
        return dialogos;
    }

    @Override
    public boolean registrarDialogoAtivo(ComoDialogo pComunicacao) {
        try {
            if (pComunicacao.isUmDialogoEntrePessoas()) {
                getComunicacoesEntreUsrAguardandoResposta().put(pComunicacao.getCodigoSelo(), pComunicacao.getComoDialogoEntrePesoas());
            } else {
                getComunicacoesAtivas().put(pComunicacao.getCodigoSelo(), pComunicacao);
            }
            return true;
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro Armazenando comunicação " + t.getMessage(), t);
            return false;
        }
    }

    @Override
    public boolean atualizarNotificacoesAtivas() {
        //Comunicação transiente não possui repositorio persistido
        return true;
    }

    @Override
    public boolean isNotificacaoExiste(ComoTipoComunicacao pTipoNotificacao, ComoUsuario pUsuario, ComoEntidadeSimples entidade, ERPTipoCanalComunicacao... pCanal) {

        throw new UnsupportedOperationException("Implemente RepositorioComunicacao como servico de armazenamento, para ter suporte a este método, os dialogos não armazenam a entidade e o ID da entidade vinculada");
    }

    private class OrdemComunicacaoMaisNovoPrimeiro implements Comparator<ComoDialogo> {

        @Override
        public int compare(ComoDialogo o1, ComoDialogo o2) {

            return (o1.getDataHoraDisparo().getTime() < o2.getDataHoraDisparo().getTime() ? 1 : -1);

        }

    }

    @Override
    public ComoDialogo getDialogoAtivoByCodigoSelo(String pCodigoSelo) {
        if (getComunicacoesAtivas().containsKey(pCodigoSelo)) {
            return getComunicacoesAtivas().get(pCodigoSelo);
        }
        if (getComunicacoesEntreUsrAguardandoResposta().containsKey(pCodigoSelo)) {
            return getComunicacoesEntreUsrAguardandoResposta().get(pCodigoSelo);
        }
        //TODO BUSCAR EM NOTIFICAÇÔES
        return null;
    }

    @Override
    public boolean removerDialogoAtivo(String pCodigoSelo) {

        if (!getComunicacoesAtivas().containsKey(pCodigoSelo) && !getComunicacoesEntreUsrAguardandoResposta().containsKey(pCodigoSelo)) {
            return false;
        }
        if (getComunicacoesEntreUsrAguardandoResposta().containsKey(pCodigoSelo)) {
            getComunicacoesEntreUsrAguardandoResposta().remove(pCodigoSelo);
        }
        if (getComunicacoesAtivas().containsKey(pCodigoSelo)) {
            getComunicacoesAtivas().remove(pCodigoSelo);
        }

        return true;
    }

}
