package br.gov.rio.cor.primus.recursos.util;

import java.util.Collection;

public class CollectionUtil {

	public static void initializeCollection(Collection<?> collection) {
		/* Inicializar a Collection devido ao problema de sessão e o Lazy*/
	    // works with Hibernate EM 3.6.1-SNAPSHOT
	    if(collection == null) {
	        return;
	    }
	    collection.iterator().hasNext();
	}
}
