package tn.esprit.autoloc.service;

public interface IGenericService<T, ID> extends ICreateService<T>,
        IReadOnlyService<T, ID>, IUpdateDeleteService<T, ID> {
}
