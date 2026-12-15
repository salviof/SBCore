/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.SBCore.modulos.objetos.registro;

import com.super_bits.modulosSB.SBCore.modulos.fabrica.ComoFabrica;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoCampo;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.anotacoes.InfoObjetoSB;
import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoEntidadeVinculadoAEnum;

/**
 *
 *
 * Precisa ser compatível, com fabrica que não tem getRegistro
 *
 * @author salvio
 */
@InfoObjetoSB(plural = "Itens genericos da fábrica", tags = "itemGEnerico")
public class EntidadeItemFabricaGenerico extends EntidadeSimples implements ComoEntidadeVinculadoAEnum {

    @InfoCampo(tipo = FabTipoAtributoObjeto.ID)
    private Long id;

    @InfoCampo(tipo = FabTipoAtributoObjeto.NOME)
    private String nome;
    private final ComoFabrica fabrica;

    public EntidadeItemFabricaGenerico(ComoFabrica pFabrica) {
        fabrica = pFabrica;
        nome = pFabrica.toString();
        id = new Long(nome.hashCode());
    }

    public ComoFabrica getFabrica() {
        return fabrica;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public ComoFabrica getEnumVinculado() {
        return getFabrica();
    }

    @Override
    public void setEnumVinculado(ComoFabrica cf) {
        if (cf != fabrica) {
            throw new UnsupportedOperationException("fábrica é imutável");
        }
    }

}
