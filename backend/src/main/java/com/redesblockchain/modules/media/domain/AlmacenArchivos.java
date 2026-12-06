package com.redesblockchain.modules.media.domain;

import java.util.Optional;

/**
 * Puerto de almacenamiento de los archivos subidos. Lo implementa la infraestructura;
 * el dominio solo sabe que un contenido se guarda con una clave y se recupera con ella.
 */
public interface AlmacenArchivos {

    void guardar(String clave, byte[] contenido);

    Optional<byte[]> leer(String clave);
}
