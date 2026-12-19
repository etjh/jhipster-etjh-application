import React, { useEffect, useState } from 'react';
import { Button, Table } from 'react-bootstrap';
import { TextFormat, Translate, getSortState } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_LOCAL_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities } from './contact-moment.reducer';

export const ContactMoment = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const contactMomentList = useAppSelector(state => state.swinkedin.contactMoment.entities);
  const loading = useAppSelector(state => state.swinkedin.contactMoment.loading);

  const getAllEntities = () => {
    dispatch(
      getEntities({
        sort: `${sortState.sort},${sortState.order}`,
      }),
    );
  };

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?sort=${sortState.sort},${sortState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [sortState.order, sortState.sort]);

  const sort = p => () => {
    setSortState({
      ...sortState,
      order: sortState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handleSyncList = () => {
    sortEntities();
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = sortState.sort;
    const { order } = sortState;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  return (
    <div>
      <h2 id="contact-moment-heading" data-cy="ContactMomentHeading">
        <Translate contentKey="swinkedInApp.contactMoment.home.title">Contact Moments</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" variant="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="swinkedInApp.contactMoment.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/contact-moment/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="swinkedInApp.contactMoment.home.createLabel">Create new Contact Moment</Translate>
          </Link>
        </div>
      </h2>
      <div className="table-responsive">
        {contactMomentList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="swinkedInApp.contactMoment.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('moment')}>
                  <Translate contentKey="swinkedInApp.contactMoment.moment">Moment</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('moment')} />
                </th>
                <th className="hand" onClick={sort('description')}>
                  <Translate contentKey="swinkedInApp.contactMoment.description">Description</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('description')} />
                </th>
                <th>
                  <Translate contentKey="swinkedInApp.contactMoment.swinkedInContact">Swinked In Contact</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {contactMomentList.map(contactMoment => (
                <tr key={`entity-${contactMoment.id}`} data-cy="entityTable">
                  <td>
                    <Button as={Link as any} to={`/contact-moment/${contactMoment.id}`} variant="link" size="sm">
                      {contactMoment.id}
                    </Button>
                  </td>
                  <td>
                    {contactMoment.moment ? <TextFormat type="date" value={contactMoment.moment} format={APP_LOCAL_DATE_FORMAT} /> : null}
                  </td>
                  <td>{contactMoment.description}</td>
                  <td>
                    {contactMoment.swinkedInContact ? (
                      <Link to={`/swinked-in-contact/${contactMoment.swinkedInContact.id}`}>{contactMoment.swinkedInContact.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button
                        as={Link as any}
                        to={`/contact-moment/${contactMoment.id}`}
                        variant="info"
                        size="sm"
                        data-cy="entityDetailsButton"
                      >
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button
                        as={Link as any}
                        to={`/contact-moment/${contactMoment.id}/edit`}
                        variant="primary"
                        size="sm"
                        data-cy="entityEditButton"
                      >
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (globalThis.location.href = `/contact-moment/${contactMoment.id}/delete`)}
                        variant="danger"
                        size="sm"
                        data-cy="entityDeleteButton"
                      >
                        <FontAwesomeIcon icon="trash" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.delete">Delete</Translate>
                        </span>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && (
            <div className="alert alert-warning">
              <Translate contentKey="swinkedInApp.contactMoment.home.notFound">No Contact Moments found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default ContactMoment;
