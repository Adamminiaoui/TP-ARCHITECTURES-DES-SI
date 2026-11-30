package tn.esprit.autoloc.service;

public interface IGenericService<T, K> extends ICreateService<T>,
        IReadOnlyService<T, K>, IUpdateDeleteService<T, K> {
}
