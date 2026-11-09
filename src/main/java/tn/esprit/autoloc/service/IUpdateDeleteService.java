package tn.esprit.autoloc.service;

public interface IUpdateDeleteService<T, ID> {

    T update(ID id, T entity);

    void deleteById(ID id);
}
