package api.dao.comparison;

import api.models.BaseModel;
import org.assertj.core.api.AbstractAssert;

public class DaoAndModelAssertions {
    private static final DaoComparator COMPARATOR = new DaoComparator();

    public static DaoModelAssert assertThat(BaseModel apiModel, Object daoModel) {
        return new DaoModelAssert(apiModel, daoModel);
    }

    public static class DaoModelAssert extends AbstractAssert<DaoModelAssert, BaseModel> {

        private final Object daoModel;

        private DaoModelAssert(BaseModel apiModel, Object daoModel) {
            super(apiModel, DaoModelAssert.class);
            this.daoModel = daoModel;
        }

        public DaoModelAssert match() {
            isNotNull();

            if (daoModel == null) {
                failWithMessage("DAO model should not be null");
            }

            COMPARATOR.compare(actual, daoModel);
            return this;
        }
    }
}
