package Persistencia;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
/**
 * Esta clase permite agregar objetos a un archivo ya existente sin que
 * se vuelva a escribir la cabecera del ObjectOutputStream.
 *
 * Normalmente, si usamos ObjectOutputStream para hacer "append",
 * Java escribe otra cabecera y el archivo queda corrupto.
 *
 * Para evitar eso, esta clase sobrescribe writeStreamHeader() y lo deja vacio,
 * de modo que SOLO el primer objeto lleva cabecera y los siguientes no.
 *
 * Asi podemos guardar varios objetos seguidos en el mismo archivo
 * y leerlos despues sin errores.
 */

public class AddableObjectOutputStream extends ObjectOutputStream {
    public AddableObjectOutputStream(OutputStream out)
            throws IOException { super(out); }
    @Override
    protected void writeStreamHeader() throws IOException { }
}