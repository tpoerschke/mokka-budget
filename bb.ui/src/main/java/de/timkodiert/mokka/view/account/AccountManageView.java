package de.timkodiert.mokka.view.account;

import java.util.Optional;
import javax.inject.Inject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jspecify.annotations.Nullable;

import de.timkodiert.mokka.dialog.DialogFactory;
import de.timkodiert.mokka.domain.AccountCrudService;
import de.timkodiert.mokka.domain.AccountDTO;
import de.timkodiert.mokka.i18n.LanguageManager;
import de.timkodiert.mokka.table.cell.CurrencyTableCell;
import de.timkodiert.mokka.view.FxmlResource;
import de.timkodiert.mokka.view.mdv_base.BaseListManageView;

public class AccountManageView extends BaseListManageView<AccountDTO> {

    @FXML
    private TableColumn<AccountDTO, String> nameColumn;
    @FXML
    private TableColumn<AccountDTO, Number> balanceColumn;

    private final AccountCrudService crudService;

    @Inject
    public AccountManageView(FXMLLoader fxmlLoader, DialogFactory dialogFactory, LanguageManager languageManager, AccountCrudService crudService) {
        super(fxmlLoader, dialogFactory, languageManager);
        this.crudService = crudService;
    }

    @Override
    public void displayEntityById(int id) {
        detailView.setBean(crudService.readById(id));
    }

    @Override
    protected void initControls() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balance"));
        balanceColumn.setCellFactory(col -> new CurrencyTableCell<>());
    }

    @Override
    protected AccountDTO createEmptyEntity() {
        return new AccountDTO();
    }

    @Override
    protected void reloadTable(@Nullable AccountDTO updatedBean) {
        entityTable.getItems().setAll(crudService.readAll());
    }

    @FXML
    private void openNewAccount(ActionEvent actionEvent) {
        entityTable.getSelectionModel().clearSelection();
        lastSelectedRow = null;
        displayNewEntity();
    }

    @Override
    protected String getDetailViewFxmlLocation() {
        return FxmlResource.ACCOUNT_DETAIL_VIEW.getPath();
    }

    @Override
    protected AccountDTO discardChanges(AccountDTO beanToDiscard) {
        return Optional.ofNullable(crudService.readById(beanToDiscard.getId())).orElseGet(this::createEmptyEntity);
    }
}
