package com.super_bits.modulosSB.SBCore.modulos.objetos.registro;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Lists;
import com.super_bits.modulosSB.SBCore.ConfigGeral.SBCore;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCGeradorDeID;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCReflexao;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCReflexaoMetodoEmContextoDeExecucao;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCReflexaoObjeto;
import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringSlugs;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.ItfResposta;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoController;
import com.super_bits.modulosSB.SBCore.modulos.fonteDados.CentralAtributosDeObjetosSemPersistencia;
import com.super_bits.modulosSB.SBCore.modulos.geradorCodigo.model.EstruturaDeEntidade;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.UtilCRCReflexaoAtributoDeObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.UtilCRCReflexaoCaminhoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoPreparacaoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.CampoEsperado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.ItfCaminhoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.ItfCaminhoCampoInvalido;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.TIPO_ORIGEM_VALOR_CAMPO;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.CampoInstanciadoGenerico;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.CampoNaoImplementado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfAssistenteDeLocalizacao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campoInstanciado.ItfCampoInstanciado;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.excecao.ErroObtendoValorDoCampoPorReflexao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.excecao.ErroSetandoValorDeCampoPorReflexao;
import com.super_bits.modulosSB.SBCore.modulos.objetos.MapaObjetosProjetoAtual;
import com.super_bits.modulosSB.SBCore.modulos.objetos.estrutura.ItfEstruturaCampoEntidade;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.cep.TipoOrganizacaoDadosEndereco;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import org.coletivojava.fw.api.tratamentoErros.ErroPreparandoObjeto;
import org.coletivojava.fw.api.tratamentoErros.FabErro;
import org.coletivojava.fw.utilCoreBase.UtilCRCReflexaoObjetoSimples;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.proxy.HibernateProxyHelper;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeReflexivel;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoDominioEntidadeGenerico;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimplesSomenteLeitura;
import com.super_bits.modulosSB.SBCore.modulos.servicosCore.ComoServicoAtributosDeObjetos;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.acoes.ComoAcaoDoSistema;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeSimples;
import com.super_bits.modulosSB.SBCore.modulos.Controller.Interfaces.calculos.ComoValorLogico;
import java.lang.reflect.Array;
import java.util.Arrays;
import org.coletivojava.fw.utilCoreBase.UtilCRCReflexaoSimples;

/**
 *
 *
 * @author sfurbino
 */
public abstract class ComoEntidadeGenerica extends Object implements ComoDominioEntidadeGenerico, ComoEntidadeReflexivel, Serializable, Comparable<ComoEntidadeSimples> {

    protected CampoMapValores camposEsperados;
    private Map<String, ItfCampoInstanciado> mapaCamposInstanciados;
    private boolean novoBeanPreparado;
    // TODO, Justificativas para alteração de Campos
    private Map<String, String> mapaJustificativasExecucaoAcao;
    private Map<String, ItfAssistenteDeLocalizacao> mapaAssistenteLocalizacao;

    private Map<String, Field> mapaCampoPorAnotacao;
    private boolean mapeouTodosOsCampos = false;

    private Map<ComoValorLogico, Boolean> controleCalculo;
    @JsonIgnore()
    private final Object instancia;

    public static enum DEFINICAO_VIEW {

        NAO_DEFINIDO, PADRAO, PERSONALIZADO
    }

    protected ComoEntidadeGenerica() {
        super();
        instancia = this;
        this.camposEsperados = new CampoMapValores();

        UtilCRCReflexao.instanciarListas(this);

    }

    protected ComoEntidadeGenerica(Object pInstancia) {
        super();
        instancia = pInstancia;
        this.camposEsperados = new CampoMapValores();
        UtilCRCReflexao.instanciarListas(this);
    }

    protected void zerarControleCalculos() {

        getControleCalculo().keySet().stream().forEach((calc) -> {
            getControleCalculo().put(calc, false);
        });

    }

    protected Map<ComoValorLogico, Boolean> getControleCalculo() {

        if (controleCalculo == null) {
            controleCalculo = new HashMap();
        }
        return controleCalculo;
    }

    public String getTesteParametro(String pteste) {
        if (pteste == null) {
            pteste = "";
        }
        return "o parametro é" + pteste;

    }

    @JsonIgnore()
    protected Object getInstancia() {
        return instancia;
    }

    /**
     *
     *
     * A classe TipoAtributoObjetoSB Item Generico instanciado oferece todas as
     * propriedades extendidas que um campo deve ter, e possui um getValor e
     * SetValor, que acessa o campo diretamente via reflexão
     *
     *
     */
    protected class CampoIntemGenericoInstanciado extends CampoInstanciadoGenerico implements ItfCampoInstanciado {

        public CampoIntemGenericoInstanciado(Field pCampoReflection) {
            super(pCampoReflection);

        }

        @Override
        public void setValor(Object pValor) {

            aplicarValor(getInstancia(), pValor);

        }

        @Override
        public Object getValor() {

            return obterValor(getInstancia());

        }

        @Override
        public Object getParent() {
            return getInstancia();
        }

        @Override
        public boolean isSomenteLeitura() {
            return super.isSomenteLeitura(); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        }

    }

    /**
     *
     * Obtem o um Objeto do Tipo TipoAtributoObjetoSB, analizando as anotações
     * do Field ( do java reflection)
     *
     * @param pCampo
     * @return
     */
    protected ComoServicoAtributosDeObjetos getCentraldeAtributosDoObjeto(Field pCampo) {
        return new CentralAtributosDeObjetosSemPersistencia();
    }

    /**
     *
     * Retorna uma mapa de campos que não sejam estaticos de uma classe
     * contendo;
     *
     * @param object Classe Analizada
     * @return Mapa, contendo: nomeDoCampo,Field (do reflection Java)
     */
    protected static Map<String, Field> analyze(Object object) {
        try {

            if (object == null) {
                throw new NullPointerException("Erro obtendo análalise de propriedades da classe");
            }
            String teste = "";
            StringBuilder teaste = new StringBuilder();

            Map<String, Field> map = new TreeMap<>();

            Class<?> current = object.getClass();

            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    if (!map.containsKey(field.getName())) {
                        map.put(field.getName(), field);
                    }
                }

            }

            return map;
        } catch (NullPointerException | SecurityException e) {

            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro analizando propriedades da class", e);
            return new TreeMap<>();
        }
    }

    /**
     *
     * Copia todos os campos de uma classe para outra do mesmo tipo, utilizando
     * reflection
     *
     * @param dados
     */
    public void copiaDados(Object dados) {
        if (dados == null) {
            return;
        }
        Map<String, Field> fromFields = analyze(dados);
        Map<String, Field> toFields = analyze(getInstancia());
        fromFields.keySet().retainAll(toFields.keySet());

        for (Entry<String, Field> fromFieldEntry : fromFields.entrySet()) {
            final String name = fromFieldEntry.getKey();
            final Field sourceField = fromFieldEntry.getValue();
            final Field targetField = toFields.get(name);
            if (targetField.getType().isAssignableFrom(sourceField.getType())) {
                sourceField.setAccessible(true);
                if (Modifier.isFinal(targetField.getModifiers())) {
                    continue;
                }
                targetField.setAccessible(true);
                try {
                    targetField.set(getInstancia(), sourceField.get(dados));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Can't access field!");
                }
            }
        }
    }

    /**
     *
     * Valida o envio dos parametros de preparo do novo Objeto de acordo com a
     * anotação InfoPreparacaoObjeto
     *
     *
     * @param parametros
     * @throws
     * com.super_bits.modulosSB.SBCore.modulos.objetos.registro.ErroPreparandoObjeto
     */
    @Override
    public void prepararNovoObjeto(Object... parametros) throws ErroPreparandoObjeto {
        novoBeanPreparado = true;
        try {
            InfoPreparacaoObjeto infoPreparacaoObjeto = UtilCRCReflexaoObjeto.getInfoPreparacaoObjeto(this.getClass());

            if (infoPreparacaoObjeto != null) {
                UtilCRCReflexaoObjeto.validarMetodoPrepararObjeto((ComoEntidadeSimplesSomenteLeitura) this, infoPreparacaoObjeto, parametros);
            }
            UtilCRCReflexao.instanciarListas(this);
            //TODO: tentar definir automativcamente o parametro enviado, não gerar erro, a não ser que o parametro
            // corresponder a um manytoone com optional=false; atualmente a definição de atributos vinda de parametros tem sido toda manual.
        } catch (Throwable t) {
            throw new ErroPreparandoObjeto((ComoEntidadeSimplesSomenteLeitura) getInstancia(), t);

        }

    }

    protected boolean isClasseFinalPesquisa(Class pClasse) {
        return (pClasse == ComoEntidadeGenerica.class || pClasse == Object.class);

    }

    /**
     *
     * Retorna o TipoAtributoObjetoSB de acordo com a Anotação
     *
     * @param pNomedaAnotacao
     * @return
     */
    protected Field getCampoByAnotacao(FabTipoAtributoObjeto pNomedaAnotacao) {
        Class classeEntidade = null;
        try {
            if (getInstancia() instanceof HibernateProxy) {
                classeEntidade = HibernateProxyHelper.getClassWithoutInitializingProxy(this.getClass());
            } else {

                classeEntidade = getInstancia().getClass();
            }
        } catch (Throwable t) {
            classeEntidade = getInstancia().getClass();
        }
        Field campo = UtilCRCReflexaoCaminhoCampo.getSBCampobyTipoCampo(classeEntidade, pNomedaAnotacao);
        return campo;

    }

    /**
     *
     * Cria um campo Esperado que não é obrigatório
     *
     *
     * @param pCampo
     * @deprecated
     */
    @Deprecated
    protected void adcionaCampoEsperado(CampoEsperado pCampo) {
        adcionaCampoEsperado(pCampo, false);
    }

    /**
     *
     * Quando um Objeto generico é criado, é nescessário especificar quais os
     * campos devem ser anotados ao extender a classe exemplo: Uma classe
     * abstrata que implementa ComoDominioEntidadeGenerico deve ter em seu
     * constructor
     *
     * adcionaCampoEsperado(new
     * CampoEsperado(FabTipoAtributoObjeto.NOME_CURTO),true);
     * adcionaCampoEsperado(new CampoEsperado(FabTipoAtributoObjeto.ID),true);
     *
     * Desta forma sempre que a Classe for instanciada e estes campos NãO
     * tiverem sido anotados o sistema irá disparar um erro do tipo PARATUDO
     *
     * @param pCampo TipoAtributoObjetoSB que deve ser instanciado com o
     * FabCampo
     * @param pObrigatorio (Especifica que a anotação de um campo deste tipo é
     * obrigatória na classe).
     */
    protected final void adcionaCampoEsperado(CampoEsperado pCampo, boolean pObrigatorio) {

        try {
            Field campo = null;
            try {

                if (getInstancia() instanceof HibernateProxy || this.getClass().getSimpleName().indexOf("$") > 0) {
                    try {
                        Class classe = UtilCRCReflexaoObjeto.getClassExtraindoProxy(this.getClass().getSimpleName());
                        campo = UtilCRCReflexaoCaminhoCampo.getSBCampobyTipoCampo(classe, pCampo.getTipoCampo());
                    } catch (Throwable t) {

                    }
                } else {

                }
            } catch (Throwable t) {
                // Caso não tenha o objeto HibernateProxy ignora o erro
            }
            if (campo == null) {
                campo = getCampoByAnotacao(pCampo.getTipoCampo());
            }
            pCampo.setAnotacaoObrigatoria(pObrigatorio);
            if (campo != null) {
                pCampo.setCampoReflex(campo);
                pCampo.setFoiAnotado(true);

            } else {
                pCampo.setFoiAnotado(false);
                if (pObrigatorio) {
                    if (!SBCore.isEmModoProducao()) {
                        throw new UnsupportedOperationException("Campo " + pCampo.getTipoCampo() + " obrigatório não foi implementado na classe " + this.getClass().getSimpleName());
                    }
                }
            }

            camposEsperados.AdcionaCampo(pCampo);
        } catch (Throwable e) {
            if (SBCore.isEmModoDesenvolvimento()) {
                //Campo não encontrado utilizndo o seguinte método:
                Field campo = getCampoByAnotacao(pCampo.getTipoCampo());
            }
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro registrando Atributo Obrigatório de objeto conhecido " + "em" + this.getClass().getSimpleName() + pCampo, e);

        }

    }

    /**
     *
     * Procura o primeiro campo anotado com certa anotação e seta um valor a ele
     *
     * @param tipoCampo
     * @param valor
     */
    protected void setValorByTipoCampoEsperado(FabTipoAtributoObjeto tipoCampo, Object valor) {
        try {

            setValorByFieldReflexao(getCampoReflexaoByAnotacao(tipoCampo), valor);
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro stando valor para Tipo de campo esperado (" + tipoCampo + ")->" + valor, t);
        }
    }

    /**
     *
     * Procura o primeiro campo anotado com certa anotação e seta um valor do
     * tipo primitivo int a ele
     *
     * @param tipoCampo Anotação pesquisada
     * @param valor Valor a ser configurado
     */
    protected void setValorByTipoCampoEsperado(FabTipoAtributoObjeto tipoCampo, int valor) {
        try {

            setValorByFieldReflexao(getCampoReflexaoByAnotacao(tipoCampo), valor);

        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro stando valor para Tipo de campo esperado", t);
        }
    }

    private void setValorByFieldReflexao(Field pCampoReflexao, Object valor) throws ErroSetandoValorDeCampoPorReflexao {

        try {
            if (pCampoReflexao == null) {
                throw new UnsupportedOperationException("Chamada de SetValorByFieldReflexao, com Fileld nulo em " + getInstancia());
            }
            pCampoReflexao.setAccessible(true);

            pCampoReflexao.set(getInstancia(), valor);
            return;
        } catch (IllegalArgumentException | IllegalAccessException ex) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro tentando setar novo valor para o campo " + pCampoReflexao.getName() + " na classe " + getInstancia().getClass().getSimpleName() + " via reflection", ex);
        }

        throw new ErroSetandoValorDeCampoPorReflexao();

    }

    private void setValorByFieldReflexao(Field pCampoReflexao, int valor) throws ErroSetandoValorDeCampoPorReflexao {
        pCampoReflexao.setAccessible(true);
        try {
            pCampoReflexao.set(getInstancia(), valor);
            return;
        } catch (IllegalArgumentException | IllegalAccessException ex) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro tentando setar novo valor via reflection", ex);
        }

        throw new ErroSetandoValorDeCampoPorReflexao();

    }

    private Object getValorByFieldReflexao(Field pCampoReflexao) throws ErroObtendoValorDoCampoPorReflexao {
        try {

            pCampoReflexao.setAccessible(true);

            Object valor;
            try {
                String tipoDeValor = pCampoReflexao.getType().getName();
                if (tipoDeValor.equals(String.class.toString())) {
                    valor = (String) pCampoReflexao.get(getInstancia());
                } else // System.out.println("TTTTIIIPOOOO diferente de String:"+campoReflecao.getType().getName());
                if (pCampoReflexao.getType().getName().equals("int")) {
                    // System.out.println("TTTTIIIPOOOO int");
                    valor = (Integer) pCampoReflexao.get(getInstancia());
                } else if (pCampoReflexao.getType().getName()
                        .equals("java.lang.Double")
                        || pCampoReflexao.getType().getName()
                                .equals("double")) {
                    valor = (Double) pCampoReflexao.get(getInstancia());
                } else if (pCampoReflexao.getType().getSimpleName()
                        .equals("Date")) {
                    valor = ((Date) pCampoReflexao.get(getInstancia())).toString();
                } else if (pCampoReflexao.get(getInstancia()) != null) {
                    valor = pCampoReflexao.get(getInstancia());
                    return valor;
                } else {
                    return null;
                }
                return valor;
            } catch (IllegalArgumentException | IllegalAccessException e) {
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro Obtendo Valor do Campo tipo:" + pCampoReflexao, e);
            }

        } catch (SecurityException e) {

            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro Obtendo Valor do Campo", e);
        }

        throw new ErroObtendoValorDoCampoPorReflexao();

    }

    /**
     *
     * Retorna o Valor da propriedade de acordo com a anotação
     *
     * @param tipoCampo Tipo do campo procurado
     * @return Valor da propriedade pojo anotada com o campo procurado
     */
    protected Object getValorByTipoCampoEsperado(FabTipoAtributoObjeto tipoCampo) {

        try {
            Field cp = getCampoByAnotacao(tipoCampo);
            if (cp == null) {
                return null;
            } else {
                return cp.get(this);
            }
        } catch (IllegalAccessException il) {
            Field campo = getCampoByAnotacao(tipoCampo);
            if (!campo.isAccessible()) {
                campo.setAccessible(true);

            }
            try {
                return campo.get(this);
            } catch (IllegalArgumentException | IllegalAccessException ex) {
                SBCore.RelatarErroAoUsuario(FabErro.SOLICITAR_REPARO, "erro obtendo valor pelo tipo de campo " + tipoCampo + " em " + this.getClass().getSimpleName(), ex);
                return null;
            }
        } catch (IllegalArgumentException ex) {
            SBCore.RelatarErroAoUsuario(FabErro.SOLICITAR_REPARO, "erro obtendo valor pelo tipo de campo " + tipoCampo + " em " + this.getClass().getSimpleName(), ex);
            return null;
        }
    }

    /**
     *
     * Metodo responsável para carregar o TipoAtributoObjetoSB instanciado da
     * classe
     *
     * @param pCampoReflection
     */
    private synchronized void carregaCampoInstanciado(Field pCampoReflection) {
        try {
            CampoIntemGenericoInstanciado campoformatado = (CampoIntemGenericoInstanciado) instanciarnovoCampo(pCampoReflection);
            if (mapaCamposInstanciados.get(pCampoReflection.getName()) != null) {
                throw new UnsupportedOperationException("O Campo " + pCampoReflection.getName() + " já foi instanciado");
            }
            //se encontrar adiciona duas vezes, para ser encontrado também pelo nome da anotacao
            mapaCamposInstanciados.put(pCampoReflection.getName(), campoformatado);
            InfoCampo anotacao = pCampoReflection.getAnnotation(InfoCampo.class);
            if (anotacao != null) {
                mapaCamposInstanciados.put(anotacao.tipo().toString().toUpperCase(), campoformatado);
            }
        } catch (Throwable t) {

            String nomeCampo = "Enviado campo null";
            if (pCampoReflection != null) {
                nomeCampo = pCampoReflection.getName();
            }
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro instanciando novo campo [" + nomeCampo + "] em "
                    + getInstancia().getClass().getSimpleName(), t);
        }

    }

    protected boolean isTemParametroDesteTipo(final Class pTipoParametro, Object... parametros) throws ErroPreparandoObjeto {
        if (parametros == null) {
            return false;

        }

        return Arrays.stream(parametros).filter(item -> UtilCRCReflexaoSimples.isClasseIgualOuExetende(item.getClass(), pTipoParametro)).findFirst().isPresent();
    }

    protected <Y> Y getParametroInicialEnviado(Class<Y> pTipoParametro, Object... parametros) throws ErroPreparandoObjeto {

        InfoPreparacaoObjeto anotacaoConstructor = UtilCRCReflexaoMetodoEmContextoDeExecucao.getAnotacaoNesteMetodo(InfoPreparacaoObjeto.class);
        if (anotacaoConstructor == null) {
            throw new UnsupportedOperationException("A anotação" + InfoPreparacaoObjeto.class.getSimpleName() + " é nescessária no método PrepararNovoObjeto do " + this.getClass().getSimpleName());
        }
        return UtilCRCReflexaoObjetoSimples.getParametroPrepararObjeto((ComoEntidadeSimplesSomenteLeitura) this, pTipoParametro,
                anotacaoConstructor,
                parametros);

    }

    /**
     *
     * Metodo utilizado para criação do campo instanciado, deve Ser substituído
     * caso quera mudar a regra de negocio do campo instanciado.
     *
     * Destaque para o metodo getListaDeOpções e getListaDeOpcoesAutoComplet que
     * permite obter a lista de opções disponíveis
     *
     * @param pCampoReflexao
     * @return
     */
    protected synchronized ItfCampoInstanciado instanciarnovoCampo(Field pCampoReflexao) {
        return new CampoIntemGenericoInstanciado(pCampoReflexao);
    }

    private synchronized void buildCamposPorAnotacao() {
        if (mapaCampoPorAnotacao.isEmpty()) {

            mapaCamposInstanciados = Collections.synchronizedMap(new HashMap());
            mapaCampoPorAnotacao = Collections.synchronizedMap(new HashMap());

            Class classeAnalizada = getInstancia().getClass();
            while (!UtilCRCReflexaoCaminhoCampo.isClasseBasicaSB(classeAnalizada)) {

                for (Field campoEncontrado : classeAnalizada.getDeclaredFields()) {
                    InfoCampo anotacao = campoEncontrado.getAnnotation(InfoCampo.class);
                    if (anotacao != null) {
                        mapaCampoPorAnotacao.put(anotacao.tipo().toString().toUpperCase(), campoEncontrado);
                    }
                }
                classeAnalizada = classeAnalizada.getSuperclass();
            }

        }
    }

    public synchronized Map<String, ItfCampoInstanciado> getmapaCamposInstanciados(String pCampo) {

        if (mapaCampoPorAnotacao == null) {
            mapaCamposInstanciados = Collections.synchronizedMap(new HashMap());
            mapaCampoPorAnotacao = Collections.synchronizedMap(new HashMap());
        }

        buildCamposPorAnotacao();
        boolean pesquisouanotacao = false;
        pCampo = pCampo.replaceAll("\\[]", "");
        if (mapaCamposInstanciados.containsKey(pCampo)) {
            return mapaCamposInstanciados;
        } else {

            Class classeAnalizada = getInstancia().getClass();

            while (!UtilCRCReflexaoCaminhoCampo.isClasseBasicaSB(classeAnalizada)) {

                try {
                    Field campoEncontrado = classeAnalizada.getDeclaredField(pCampo);
                    campoEncontrado.setAccessible(true);

                    carregaCampoInstanciado(campoEncontrado);
                    return mapaCamposInstanciados;
                    // Caso não encontre pelo nome, procura pela anotação
                } catch (NoSuchFieldException | SecurityException ex) {
                    if (!pesquisouanotacao) {
                        pesquisouanotacao = true;

                        if (mapaCampoPorAnotacao.containsKey(pCampo)) {
                            carregaCampoInstanciado(mapaCampoPorAnotacao.get(pCampo));
                            return mapaCamposInstanciados;
                        } else {

                        }

                    }

                }
                classeAnalizada = classeAnalizada.getSuperclass();
            }

        }

        return mapaCamposInstanciados;

    }

    @Override
    @Deprecated()
    public ItfCampoInstanciado getCampoByCaminhoCampo(ItfCaminhoCampo pCaminhoCampo) {
        return getCampoByNomeOuAnotacao(pCaminhoCampo.getCaminhoSemNomeClasse());
    }

    @Override
    public ItfCampoInstanciado getCampoInstanciadoByNomeOuAnotacao(String pNome) {
        try {
            ItfCampoInstanciado campoInstanciado = getCampoByNomeOuAnotacao(pNome);
            if (campoInstanciado == null) {
                throw new UnsupportedOperationException("Erro tendando acessar atributo " + pNome + " em " + getInstancia().getClass().getSimpleName());
            } else {
                return campoInstanciado;
            }
        } catch (Throwable t) {
            if (!SBCore.isEmModoProducao()) {
                //    SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Falha acessando atributo de Objeto em " + getInstancia().getClass().getSimpleName(), t);
            }
            return new CampoNaoImplementado();
        }

    }

    @Override
    public Object getValorCampoByCaminhoCampo(ItfCaminhoCampo pCaminhoCampo) {
        try {
            ItfCampoInstanciado campoInstanciado = getCampoByNomeOuAnotacao(pCaminhoCampo.getCaminhoSemNomeClasse());
            if (campoInstanciado == UtilCRCReflexaoCaminhoCampo.CAMPO_NAO_IMPLEMENTADO) {
                return null;
            }
            Object resposta = campoInstanciado.getValor();
            return resposta;
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro obtendo valor de campo:" + pCaminhoCampo + " na classe " + getInstancia().getClass().getSimpleName(), t);
            throw new UnsupportedOperationException("impossivel obter valor pelo caminho do campo");
        }

    }

    /**
     *
     *
     * O objeto campo instanciado, permite acessar e alterar o atributo via
     * propriedade .valor e utilizar outras opções como:
     *
     * .listaDepcoes .mascara .label .regex -> e muito mais
     *
     * @param pNomeOuANotacao Nome do TipoAtributoObjetoSB, ou String com O nome
     * do enum referente ao tipoCampo da anotação @InfoCampo
     * @return Um campo instanciado completo
     */
    public ItfCampoInstanciado ggetCampoetCampoInstanciadoByNomeOuAnotacao(String pNomeOuANotacao) {
        return getCampoByNomeOuAnotacao(pNomeOuANotacao);
    }

    /**
     * Depreciado, (nomeclatura incorreta) Utilize:
     *
     * @see #getCampoInstanciadoByNomeOuAnotacao(java.lang.String)
     *
     * @param pNomeOuANotacao
     * @see #getCampoInstanciadoByNomeOuAnotacao(java.lang.String)
     */
    @Override
    @Deprecated
    public ItfCampoInstanciado getCampoByNomeOuAnotacao(final String pNomeOuANotacao) {

        if (UtilCRCReflexaoCaminhoCampo.isUmCampoSeparador(pNomeOuANotacao)) {
            return UtilCRCReflexaoCaminhoCampo.getCampoSeparador(pNomeOuANotacao);
        }
        int quantidade = UtilCRCReflexaoCaminhoCampo.getQuantidadeSubCampos(pNomeOuANotacao);

        if (quantidade == 1) {
            TIPO_ORIGEM_VALOR_CAMPO tipoOrigem = UtilCRCReflexaoCaminhoCampo.getTipoCampoLista(pNomeOuANotacao);

            switch (tipoOrigem) {
                case VALOR_COM_LISTA:
                case VALOR_LIVRE:
                    return getmapaCamposInstanciados(pNomeOuANotacao).get(pNomeOuANotacao);
                case VALORES_COM_LISTA:
                case VALORES_LIVRE:
                    String nomeCampoSemIndice = UtilCRCReflexaoCaminhoCampo.getListaSemColchete(pNomeOuANotacao);
                    return getmapaCamposInstanciados(nomeCampoSemIndice).get(nomeCampoSemIndice);

                case REGISTRO_ESTATICO_DA_LISTA:
                    int idIndiceCampo = UtilCRCReflexaoCaminhoCampo.getIdCampoDaLista(pNomeOuANotacao);
                    String nomeCampoSemIndice2 = UtilCRCReflexaoCaminhoCampo.getListaSemColchete(pNomeOuANotacao);
                    ItfCampoInstanciado cp = getmapaCamposInstanciados(nomeCampoSemIndice2).get(nomeCampoSemIndice2);

                    cp.setIndiceValorLista(idIndiceCampo);
                    return cp;
                default:
                    throw new AssertionError(tipoOrigem.name());

            }

        } else {

            String nomeProximoObjeto = UtilCRCReflexaoCaminhoCampo.getStrPrimeiroCampoDoCaminhoCampo(pNomeOuANotacao);

            TIPO_ORIGEM_VALOR_CAMPO tipo = UtilCRCReflexaoCaminhoCampo.getTipoCampoLista(nomeProximoObjeto);

            if (tipo.equals(TIPO_ORIGEM_VALOR_CAMPO.REGISTRO_ESTATICO_DA_LISTA)) {

                int idReflexao = UtilCRCReflexaoCaminhoCampo.getIdCampoDaLista(nomeProximoObjeto);
                String nomeCampoSemIndice = UtilCRCReflexaoCaminhoCampo.getListaSemColchete(nomeProximoObjeto);
                ItfCampoInstanciado lista = getmapaCamposInstanciados(nomeCampoSemIndice).get(nomeCampoSemIndice);
                ComoEntidadeSimples itemDaLista = (ComoEntidadeSimples) ((List) lista.getValor()).get(idReflexao);
                String nomeProximoCAmpo = UtilCRCReflexaoCaminhoCampo.getStrCaminhoCampoSemPrimeiroCampo(pNomeOuANotacao);
                return itemDaLista.getCampoByNomeOuAnotacao(nomeProximoCAmpo);

            } else {

                ItfCampoInstanciado itemAtual = getmapaCamposInstanciados(nomeProximoObjeto).get(nomeProximoObjeto);

                if (itemAtual == null) {
                    return UtilCRCReflexaoCaminhoCampo.CAMPO_NAO_IMPLEMENTADO;
                }

                ComoEntidadeGenerica valorItem = (ComoEntidadeGenerica) itemAtual.getValor();

                if (valorItem == null) {

                    return UtilCRCReflexaoCaminhoCampo.CAMPO_NAO_IMPLEMENTADO;

                }
                String nomeRestante = UtilCRCReflexaoCaminhoCampo.getStrCaminhoCampoSemPrimeiroCampo(pNomeOuANotacao);
                String campoAnterior = pNomeOuANotacao.replace("." + nomeRestante, "");
                ItfCampoInstanciado proximoCampo = valorItem.getCampoByNomeOuAnotacao(nomeRestante);

                if (proximoCampo == null) {
                    throw new UnsupportedOperationException(nomeRestante + "o Caminhio nao foi encontrado em " + valorItem);
                }

                proximoCampo.setCampoInstanciadoRaiz(getCampoInstanciadoByNomeOuAnotacao(campoAnterior));
                return proximoCampo;

            }
        }
    }

    @Override
    public ItfCampoInstanciado getCampoInstanciadoByAnotacao(FabTipoAtributoObjeto pTipocampo) {
        return getCampoByNomeOuAnotacao(pTipocampo.toString());
    }

    @Override
    public Field getCampoReflexaoByAnotacao(FabTipoAtributoObjeto pInfoCampo) {
        return UtilCRCReflexaoCaminhoCampo.getSBCampobyTipoCampo(getInstancia().getClass(), pInfoCampo);
    }

    @Override
    public boolean isTemCampoAnotado(FabTipoAtributoObjeto pCampo) {
        return UtilCRCReflexaoCaminhoCampo.getSBCampobyTipoCampo(getInstancia().getClass(), pCampo) != null;
    }

    @Override
    public String getNomeCampo(FabTipoAtributoObjeto pInfocampo) {
        try {
            Field campo = UtilCRCReflexaoCaminhoCampo.getSBCampobyTipoCampo(getInstancia().getClass(), pInfocampo);
            if (campo == null) {
                throw new UnsupportedOperationException("a anotação " + pInfocampo + " não foi encontrada em " + getInstancia().getClass().getSimpleName());
            }
            return campo.getName();
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro obtendo nome do campo em" + getInstancia().getClass().getSimpleName() + "<b>Utilize isTem campo anotado para verificar se o item possui ou não este campo declarado </b>", t);
            return null;
        }
    }

    @Override
    @Deprecated
    public List<ItfCaminhoCampoInvalido> getCamposInvalidos() {

        throw new UnsupportedOperationException("A lista de campos instanciaados está sob análise, sem tempo previsto para retorno do desenvolivmento");

    }

    @Override
    @Deprecated
    public List<ItfCampoInstanciado> getCamposInstaciadosInvalidos() {

        throw new UnsupportedOperationException("A lista de campos instanciaados invalidos está sob análise, sem tempo previsto para retorno do desenvolivmento");

    }

    /**
     *
     * Localiza o nomeCurto, retira acentos, espaços e caracteres especiais,
     * coloca tudo em maiusculo, e calcula o hash desta palavra
     *
     * Exemplo de utilização: Para integrar ids em sistemas diferentes
     *
     *
     * @return
     */
    @Override
    public Long configIDPeloNome() {
        try {

            String nomeparaHash = (String) getValorByTipoCampoEsperado(FabTipoAtributoObjeto.NOME);

            if (nomeparaHash == null) {
                throw new UnsupportedOperationException("Erro configurando id pelo nome, o campo que identifica" + FabTipoAtributoObjeto.NOME + " retornou nulo");
            }

            Long id = UtilCRCGeradorDeID.gerarIdUnicoLetrasDaString(nomeparaHash);
            setValorByTipoCampoEsperado(FabTipoAtributoObjeto.ID, id);
            return id;
        } catch (Throwable t) {

            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro tentando definir o ID para o item" + getInstancia().getClass().getName(), t);
            return 0l;
        }
    }

    /**
     *
     *
     *
     * @return Todos os campos Instanciados do Objeto
     */
    @Deprecated
    public List<ItfCampoInstanciado> getTodosCamposInstanciados() {

        if (mapeouTodosOsCampos) {
            return Lists.newLinkedList(mapaCamposInstanciados.values());
        }

        for (Class classse : UtilCRCReflexao.getClasseESubclassesAteClasseBaseDeEntidade(getInstancia().getClass())) {
            for (Field campo : classse.getDeclaredFields()) {
                getCampoByNomeOuAnotacao(campo.getName());
            }
        }
        mapeouTodosOsCampos = true;
        return Lists.newLinkedList(mapaCamposInstanciados.values());
    }

    @Override
    public List<ItfCaminhoCampo> getEntidadesVinculadas() {

        return Lists.newArrayList(UtilCRCReflexaoCaminhoCampo.getCamposComSubCamposDaClasse(getInstancia().getClass()).values());

    }

    /**
     *
     * @param pCaminho
     * @return
     */
    @Override
    public ComoEntidadeSimples getItemPorCaminhoCampo(ItfCaminhoCampo pCaminho
    ) {
        try {

            // to do substituir por acesso direto sem precisar instanciar o CampoInstanciado
            return (ComoEntidadeSimples) getCampoByNomeOuAnotacao(pCaminho.getCaminhoSemNomeClasse()).getValor();
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro tentando obter item por caminho do campo" + pCaminho, t);
        }
        return null;
    }

    @Override
    public List<ComoEntidadeSimples> getListaPorCaminhoCampo(ItfCaminhoCampo pCaminho
    ) {
        try {

            return (List) getCampoByNomeOuAnotacao(pCaminho.getCaminhoSemNomeClasse()).getValor();
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro tentando obter item por caminho do campo " + pCaminho, t);
        }
        return null;
    }

    @Override
    public ComoEntidadeSimples getBeanSimplesPorNomeCampo(String pNomeCampo
    ) {

        try {
            ComoEntidadeSimples ret = null;
            if (pNomeCampo == null) {
                throw new UnsupportedOperationException("String nula enviada para obter um bean simples por nome campo");
            }
            try {

                Field cp = getClass().getDeclaredField(pNomeCampo);
                cp.setAccessible(true);
                ret = (ComoEntidadeSimples) cp.get(getInstancia());
            } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException ex) {
                SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Campo: [" + pNomeCampo + "] não encontrado na classe : [" + getClass().getSimpleName() + "]", ex);
            }
            return ret;
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro tentando obter campo BenSimples pelo nome" + pNomeCampo, t
            );
        }
        return null;
    }

    @Override
    public String getNomeDoObjeto() {
        return UtilCRCReflexaoObjeto.getNomeDoObjetoPorAnotacaoInfoClasse(getInstancia().getClass());
    }

    @Override
    public String getNomeDoObjetoPlural() {
        return UtilCRCReflexaoObjeto.getNomeObjetoPlural((Class<? extends ComoDominioEntidadeGenerico>) getInstancia().getClass());
    }

    /**
     *
     * Adiciona um novo item na em uma lista da entidade ex:
     *
     * uma classe chamada EntidadeParanormal contendo private List<Pedidos>
     * meusPedidos;
     *
     * ao chamar adicionarItemNaLista("meusPedidos") um novo pedido é adicionado
     * na lista
     *
     * @param nomeDaLista
     */
    @Override
    public void adicionarItemNaLista(String nomeDaLista
    ) {
        nomeDaLista = nomeDaLista.replace("[]", "");
        try {
            Field campo = getInstancia().getClass().getDeclaredField(nomeDaLista);
            campo.setAccessible(true);
            List lista = (List) campo.get(getInstancia());
            Class classeTipo = UtilCRCReflexaoAtributoDeObjeto.getClasseGenerica(campo);

            lista.add(classeTipo.newInstance());
        } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException | InstantiationException ex) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro adicionando registro em  lista:" + nomeDaLista, ex);
        }
    }

    public EstruturaDeEntidade getEstruturaDaEntidade() {
        return MapaObjetosProjetoAtual.getEstruturaObjeto(getInstancia().getClass());
    }

    public String getXhtmlVisualizacao() {
        return MapaObjetosProjetoAtual.getVisualizacaoDoObjeto(getInstancia().getClass());
    }

    public ItfResposta executarAcao(ComoAcaoController pAcao) {
        //Method metodo UtilCRCReflexao.getMetodoByAcao(pAcao);
        throw new UnsupportedOperationException("Ainda não implementado");
        //metodo.invoke(metodo.get, args)
    }

    @Override
    public void adicionarJustificativaExecucaoAcao(ComoAcaoDoSistema pAcao, String pJustificativa) {
        if (mapaJustificativasExecucaoAcao == null) {
            mapaJustificativasExecucaoAcao = new HashMap<>();
        }
        mapaJustificativasExecucaoAcao.put(pAcao.getNomeUnico(), pJustificativa);
    }

    @Override
    public String getJustificativa(ComoAcaoDoSistema pAcao) {
        if (mapaJustificativasExecucaoAcao == null) {
            return null;
        }
        return mapaJustificativasExecucaoAcao.get(pAcao.getNomeUnico());
    }

    protected String gerarSlug() {
        ComoEntidadeSimples bean = (ComoEntidadeSimples) getInstancia();
        return UtilCRCStringSlugs.gerarSlugSimples(bean.getNome()) + "-" + bean.getId();
    }

    @Override
    public List<ItfCampoInstanciado> getCamposInstanciados() {
        List<ItfCampoInstanciado> camposInstanciados = new ArrayList<>();
        for (ItfEstruturaCampoEntidade estrutura : getEstruturaDaEntidade().getCampos()) {
            camposInstanciados.add(getCampoInstanciadoByNomeOuAnotacao(estrutura.getNomeDeclarado()));
        }
        return camposInstanciados;
    }

    public boolean isNovoBeanPreparado() {
        return novoBeanPreparado;
    }

    @Override
    public void adicionarSubItem(String pNomeCampo) {
        try {
            Class classe = getInstancia().getClass();
            Field campo = classe.getDeclaredField(pNomeCampo);
            campo.setAccessible(true);
            Class tipoItem = UtilCRCReflexao.getClasseGenericaDaClasseDoCampo(campo);
            ((List) campo.get(getInstancia())).add(tipoItem.newInstance());
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro adicionando item em campo" + pNomeCampo, t);
        }

    }

    @Override
    public ItfAssistenteDeLocalizacao getAssistenteLocalizacao(ItfCampoInstanciado pCampoInstanciado, TipoOrganizacaoDadosEndereco pTipo) {
        if (mapaAssistenteLocalizacao == null) {
            return null;
        } else {

            return mapaAssistenteLocalizacao.get(pTipo.getIdentificacaoMapaAssisteBean(pCampoInstanciado));
        }
    }

    @Override
    public void adicionarAssitenteLocalizacao(ItfAssistenteDeLocalizacao pLocalizacao) {

        if (mapaAssistenteLocalizacao == null) {
            mapaAssistenteLocalizacao = new HashMap<>();
        }

        mapaAssistenteLocalizacao.put(pLocalizacao.getIdentificacaoMapa(), pLocalizacao);

    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        try {
            ComoDominioEntidadeGenerico novoObjeto = (ComoDominioEntidadeGenerico) getInstancia().getClass().newInstance();
            novoObjeto.copiaDados(getInstancia());
            return novoObjeto; //To change body of generated methods, choose Tools | Templates.
        } catch (Throwable t) {
            SBCore.RelatarErro(FabErro.SOLICITAR_REPARO, "Erro TEntando criar clone do Objeto", t);
            return null;
        }
    }

    @Override
    public int compareTo(ComoEntidadeSimples o) {

        try {
            return ((ComoEntidadeSimples) getInstancia()).getNome().compareTo(o.getNome());
        } catch (Throwable t) {
            return -1;
        }

    }

    @Override
    public String toString() {
        try {
            ComoEntidadeSimplesSomenteLeitura itemSimples = (ComoEntidadeSimplesSomenteLeitura) getInstancia();
            if (getInstancia().getClass().getSimpleName().contains("$")) {

                if (itemSimples.getId() == null) {
                    return getInstancia().getClass().getSimpleName() + "_" + itemSimples.getNome();
                }
                if (itemSimples.getId() != 0) {
                    return UtilCRCReflexaoObjeto.getClassExtraindoProxy(getInstancia().getClass().getSimpleName()).getSimpleName() + "_" + itemSimples.getId();
                } else {

                    return UtilCRCReflexaoObjeto.getClassExtraindoProxy(getInstancia().getClass().getSimpleName()).getSimpleName() + "_" + itemSimples.getId() + "_" + itemSimples.getNome();
                }

            } else {

                if (itemSimples.getId() == null) {
                    return getInstancia().getClass().getSimpleName() + "_" + itemSimples.getNome();
                }

                if (itemSimples.getId() != 0) {
                    return getInstancia().getClass().getSimpleName() + "_" + itemSimples.getId();
                }

                return getInstancia().getClass().getSimpleName() + "_" + itemSimples.getId() + "_" + itemSimples.getNome();
            }

        } catch (Throwable t) {
            return super.toString(); //To change body of generated methods, choose Tools | Templates.
        }

    }

    @Override
    public int hashCode() {
        try {
            return toString().hashCode();
        } catch (Throwable t) {
            return super.hashCode();
        }

    }

    @Override
    @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
    public boolean equals(Object obj) {
        try {
            return obj.hashCode() == getInstancia().hashCode();
        } catch (Throwable t) {
            return super.equals(obj);
        }
    }

}
