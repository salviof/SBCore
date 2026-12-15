/*
 *  Desenvolvido pela equipe Super-Bits.com CNPJ 20.019.971/0001-90

 */
package com.super_bits.modulosSB.SBCore.modulos.objetos.registro;

import com.super_bits.modulosSB.SBCore.modulos.objetos.InfoCampos.campo.FabTipoAtributoObjeto;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author salvio
 */
public class EntidadeItemFabricaGenericoTest {

    @Test
    public void testSomeMethod() {
        EntidadeItemFabricaGenerico entidade = new EntidadeItemFabricaGenerico(FabTipoAtributoObjeto.NOME);
        System.out.println(entidade.getNome());;
    }

}
