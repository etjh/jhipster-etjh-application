import dayjs from 'dayjs';

import { ISwinkedInContact } from 'app/shared/model/swinked-in-contact.model';

export interface IContactMoment {
  id?: number;
  moment?: dayjs.Dayjs | null;
  description?: string | null;
  swinkedInContact?: ISwinkedInContact | null;
}

export const defaultValue: Readonly<IContactMoment> = {};
