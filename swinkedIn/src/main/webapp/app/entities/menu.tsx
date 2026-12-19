import React from 'react';
import { Translate } from 'react-jhipster';

import MenuItem from 'app/shared/layout/menus/menu-item';

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/swinked-in-contact">
        <Translate contentKey="global.menu.entities.swinkedInContact" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/contact-moment">
        <Translate contentKey="global.menu.entities.contactMoment" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/expert">
        <Translate contentKey="global.menu.entities.expert" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/domain">
        <Translate contentKey="global.menu.entities.domain" />
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
