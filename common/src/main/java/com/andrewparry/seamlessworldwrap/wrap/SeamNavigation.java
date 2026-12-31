package com.andrewparry.seamlessworldwrap.wrap;

/** Added by mixin to mob navigation: moves the path along when the mob is moved back into range. */
public interface SeamNavigation {

    void seamless$shiftPath(int sx, int sz);
}
