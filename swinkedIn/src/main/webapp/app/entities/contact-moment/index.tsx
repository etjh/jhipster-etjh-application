import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ContactMoment from './contact-moment';
import ContactMomentDeleteDialog from './contact-moment-delete-dialog';
import ContactMomentDetail from './contact-moment-detail';
import ContactMomentUpdate from './contact-moment-update';

const ContactMomentRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ContactMoment />} />
    <Route path="new" element={<ContactMomentUpdate />} />
    <Route path=":id">
      <Route index element={<ContactMomentDetail />} />
      <Route path="edit" element={<ContactMomentUpdate />} />
      <Route path="delete" element={<ContactMomentDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ContactMomentRoutes;
