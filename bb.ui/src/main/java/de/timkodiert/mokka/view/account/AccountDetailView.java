package de.timkodiert.mokka.view.account;

import java.net.URL;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Predicate;

import jakarta.inject.Inject;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

import de.timkodiert.mokka.dialog.DialogFactory;
import de.timkodiert.mokka.domain.AccountCrudService;
import de.timkodiert.mokka.domain.AccountDTO;
import de.timkodiert.mokka.i18n.LanguageManager;
import de.timkodiert.mokka.ui.control.MoneyTextField;
import de.timkodiert.mokka.validation.ValidationResult;
import de.timkodiert.mokka.validation.ValidationWrapperFactory;
import de.timkodiert.mokka.view.mdv_base.EntityBaseDetailView;

public class AccountDetailView extends EntityBaseDetailView<AccountDTO> implements Initializable {

    @FXML
    private BorderPane root;
    @FXML
    private TextField nameTextField;
    @FXML
    private MoneyTextField balanceReferenceTextField;
    @FXML
    private DatePicker balanceReferenceDatePicker;
    @FXML
    private MoneyTextField balanceTextField;

    @FXML
    private Button saveButton;
    @FXML
    private Button discardButton;

    private final LanguageManager languageManager;
    private final AccountCrudService crudService;

    @Inject
    public AccountDetailView(ValidationWrapperFactory<AccountDTO> validationWrapperFactory, LanguageManager languageManager, AccountCrudService crudService) {
        super(validationWrapperFactory);
        this.languageManager = languageManager;
        this.crudService = crudService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        root.disableProperty().bind(beanAdapter.isEmpty());
        saveButton.disableProperty().bind(beanAdapter.dirty().not());
        discardButton.disableProperty().bind(beanAdapter.dirty().not());

        nameTextField.textProperty().bindBidirectional(beanAdapter.getProperty(AccountDTO::getName, AccountDTO::setName));
        balanceReferenceTextField.integerValueProperty().bindBidirectional(beanAdapter.getProperty(AccountDTO::getBalanceReference, AccountDTO::setBalanceReference));
        balanceReferenceDatePicker.valueProperty().bindBidirectional(beanAdapter.getProperty(AccountDTO::getBalanceReferenceDate, AccountDTO::setBalanceReferenceDate));

        balanceTextField.getTextField().setEditable(false);
        balanceTextField.integerValueProperty().bind(beanAdapter.getProperty(AccountDTO::getBalance, AccountDTO::setBalance));

        // Validierungen
        validationMap.put("name", nameTextField);
        validationMap.put("balanceReferenceDate", balanceReferenceDatePicker);
        validationWrapper.register(beanAdapter.getProperty(AccountDTO::getName, AccountDTO::setName),
                                   beanAdapter.getProperty(AccountDTO::getBalanceReferenceDate, AccountDTO::setBalanceReferenceDate));
        validationWrapper.registerCustomValidation("amountValid",
                                                   balanceReferenceTextField.getTextField(),
                                                   () -> balanceReferenceTextField.isStringFormatValid()
                                                           ? ValidationResult.valid()
                                                           : ValidationResult.error("{amount.format.valid}"),
                                                   balanceReferenceTextField.getTextField().textProperty());
    }

    @Override
    protected AccountDTO createEmptyEntity() {
        return new AccountDTO();
    }

    @Override
    public boolean save() {
        AccountDTO bean = getBean();
        if (bean == null) {
            return false;
        }
        Predicate<AccountDTO> servicePersistMethod = bean.isNew() ? crudService::create : crudService::update;
        boolean success = validate() && servicePersistMethod.test(bean);
        if (success) {
            beanAdapter.setDirty(false);
            onUpdate.accept(bean);
            return true;
        }
        return false;
    }

    @Override
    protected AccountDTO discardChanges() {
        return Optional.ofNullable(crudService.readById(Objects.requireNonNull(getBean()).getId())).orElseGet(this::createEmptyEntity);
    }

    @FXML
    private void delete(ActionEvent event) {
        AccountDTO accountDTO = this.getBean();
        if (!accountDTO.isNew() && !crudService.delete(accountDTO.getId())) {
            DialogFactory.buildErrorDialog(languageManager.get("AccountDV.alert.accountHasTurnovers")).showAndWait();
            return;
        }
        beanAdapter.setBean(null);
        onUpdate.accept(null);
    }
}
