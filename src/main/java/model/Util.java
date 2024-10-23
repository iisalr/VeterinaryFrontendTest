
package model;

import java.util.logging.Logger;

/**
 *
 * @author Sebastián Velázquez Guillén
 */
public class Util {
    
    private static final Logger LOGGER = Logger.getLogger(Util.class.getName());

    private Util() {
        throw new IllegalStateException("Utility class");
    }
    
    public static boolean validateHttpStatus(int httpStatusCode) {
        return httpStatusCode == 200 || httpStatusCode == 302 || httpStatusCode == 201;
    }
}
