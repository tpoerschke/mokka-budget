package de.timkodiert.mokka.view.unique_turnover;

import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import javax.inject.Inject;
import javax.inject.Provider;

import atlantafx.base.controls.Message;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.bootstrapicons.BootstrapIcons;
import org.kordamp.ikonli.javafx.FontIcon;

import de.timkodiert.mokka.converter.BbCurrencyStringConverter;
import de.timkodiert.mokka.converter.ReferenceStringConverter;
import de.timkodiert.mokka.dialog.StackTraceAlert;
import de.timkodiert.mokka.domain.AccountCrudService;
import de.timkodiert.mokka.domain.AccountDTO;
import de.timkodiert.mokka.domain.AccountTurnoverDTO;
import de.timkodiert.mokka.domain.CategoryCrudService;
import de.timkodiert.mokka.domain.CategoryDTO;
import de.timkodiert.mokka.domain.FixedTurnoverCrudService;
import de.timkodiert.mokka.domain.FixedTurnoverDTO;
import de.timkodiert.mokka.domain.Reference;
import de.timkodiert.mokka.domain.TurnoverDirection;
import de.timkodiert.mokka.domain.UniqueTurnoverCrudService;
import de.timkodiert.mokka.domain.UniqueTurnoverDTO;
import de.timkodiert.mokka.domain.UniqueTurnoverInformationDTO;
import de.timkodiert.mokka.i18n.LanguageManager;
import de.timkodiert.mokka.ui.control.AutoCompleteTextField;
import de.timkodiert.mokka.ui.control.MoneyTextField;
import de.timkodiert.mokka.ui.helper.Bind;
import de.timkodiert.mokka.util.ObjectUtils;
import de.timkodiert.mokka.util.StageBuilder;
import de.timkodiert.mokka.validation.TransferAccountValidation;
import de.timkodiert.mokka.validation.ValidationResult;
import de.timkodiert.mokka.validation.ValidationWrapperFactory;
import de.timkodiert.mokka.view.mdv_base.BeanAdapter;
import de.timkodiert.mokka.view.mdv_base.EntityBaseDetailView;

import static de.timkodiert.mokka.view.FxmlResource.UNIQUE_TURNOVER_INFORMATION_VIEW;

public class UniqueTurnoverDetailView extends EntityBaseDetailView<UniqueTurnoverDTO> implements Initializable {

    @FXML
    private Pane root;
    @FXML
    private TabPane tabPane;

    @FXML
    private AutoCompleteTextField billerTextField;
    @FXML
    private TextArea noteTextArea;
    @FXML
    private DatePicker datePicker;
    @FXML
    private ComboBox<Reference<AccountDTO>> accountComboBox;
    @FXML
    private Pane targetAccountContainer;
    @FXML
    private ComboBox<Reference<AccountDTO>> targetAccountComboBox;

    @FXML
    private Pane singlePositionContainer;
    @FXML
    private MoneyTextField singlePositionValueTextField;
    @FXML
    private ComboBox<Reference<CategoryDTO>> singlePositionCategoryComboBox;
    @FXML
    private ComboBox<TurnoverDirection> singlePositionDirectionComboBox;
    @FXML
    private Button splitButton;

    @FXML
    private Pane positionsTableContainer;
    @FXML
    private Button addUniqueExpenseInformationButton;
    @FXML
    private Button editUniqueExpenseInformationButton;
    @FXML
    private Button deleteUniqueExpenseInformationButton;

    @FXML
    private TableView<UniqueTurnoverInformationDTO> expenseInfoTable;
    @FXML
    private TableColumn<UniqueTurnoverInformationDTO, String> expenseInfoPositionCol;
    @FXML
    private TableColumn<UniqueTurnoverInformationDTO, String> expenseInfoValueCol;
    @FXML
    private TableColumn<UniqueTurnoverInformationDTO, String> expenseInfoCategoriesCol;

    @FXML
    private ComboBox<Reference<FixedTurnoverDTO>> fixedTurnoverComboBox;

    @FXML
    private TextField importReceiverTextField;
    @FXML
    private TextField importReferenceTextField;
    @FXML
    private TextField importPostingTextTextField;
    @FXML
    private TextField importAmountTextField;
    @FXML
    private Message amountWarningMessage;

    @FXML
    private ColumnConstraints rightColumn;

    @FXML
    private Button saveButton;
    @FXML
    private Button discardButton;

    private final BbCurrencyStringConverter bbCurrencyStringConverter;
    private final UniqueTurnoverCrudService crudService;
    private final FixedTurnoverCrudService fixedTurnoverCrudService;
    private final AccountCrudService accountCrudService;
    private final CategoryCrudService categoryCrudService;
    private final LanguageManager languageManager;
    private final Provider<StageBuilder> stageBuilderProvider;
    private final UniqueTurnoverInformationDetailViewFactory uniqueTurnoverInformationDetailViewFactory;

    private final BeanAdapter<UniqueTurnoverInformationDTO> singlePositionAdapter = new BeanAdapter<>();
    private final BooleanProperty splitMode = new SimpleBooleanProperty(false);

    @Inject
    public UniqueTurnoverDetailView(ValidationWrapperFactory<UniqueTurnoverDTO> validationWrapperFactory,
                                    BbCurrencyStringConverter bbCurrencyStringConverter,
                                    UniqueTurnoverCrudService crudService,
                                    FixedTurnoverCrudService fixedTurnoverCrudService,
                                    AccountCrudService accountCrudService,
                                    CategoryCrudService categoryCrudService,
                                    LanguageManager languageManager,
                                    Provider<StageBuilder> stageBuilderProvider,
                                    UniqueTurnoverInformationDetailViewFactory uniqueTurnoverInformationDetailViewFactory) {
        super(validationWrapperFactory);
        this.bbCurrencyStringConverter = bbCurrencyStringConverter;
        this.crudService = crudService;
        this.fixedTurnoverCrudService = fixedTurnoverCrudService;
        this.accountCrudService = accountCrudService;
        this.categoryCrudService = categoryCrudService;
        this.languageManager = languageManager;
        this.stageBuilderProvider = stageBuilderProvider;
        this.uniqueTurnoverInformationDetailViewFactory = uniqueTurnoverInformationDetailViewFactory;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        saveButton.disableProperty().bind(beanAdapter.dirty().not());
        discardButton.disableProperty().bind(beanAdapter.dirty().not());
        addUniqueExpenseInformationButton.setGraphic(new FontIcon(BootstrapIcons.PLUS));
        editUniqueExpenseInformationButton.setGraphic(new FontIcon(BootstrapIcons.PENCIL));
        deleteUniqueExpenseInformationButton.setGraphic(new FontIcon(BootstrapIcons.TRASH));
        editUniqueExpenseInformationButton.disableProperty()
                .bind(expenseInfoTable.getSelectionModel().selectedItemProperty().isNull());
        deleteUniqueExpenseInformationButton.disableProperty()
                .bind(expenseInfoTable.getSelectionModel().selectedItemProperty().isNull());

        root.disableProperty().bind(beanAdapter.isEmpty());

        expenseInfoPositionCol
                .setCellValueFactory(cellData -> new ReadOnlyStringWrapper(cellData.getValue().getLabel()));
        expenseInfoValueCol.setCellValueFactory(cellData -> {
            BbCurrencyStringConverter converter = new BbCurrencyStringConverter();
            return new ReadOnlyStringWrapper(converter.toString(cellData.getValue().getValueSigned()));
        });
        expenseInfoCategoriesCol.setCellValueFactory(cellData ->
                                                             new ReadOnlyStringWrapper(ObjectUtils.ifNull(cellData.getValue().getCategory(), Reference::name)));

        billerTextField.getAvailableEntries().addAll(crudService.getUniqueTurnoverLabels());

        fixedTurnoverComboBox.setConverter(new ReferenceStringConverter<>());
        fixedTurnoverComboBox.getItems().add(null);
        fixedTurnoverComboBox.getItems().addAll(fixedTurnoverCrudService.findAllAsReference());

        accountComboBox.setConverter(new ReferenceStringConverter<>());
        accountComboBox.getItems().addAll(accountCrudService.findAllAsReference());

        // Bindings
        billerTextField.textProperty().bindBidirectional(beanAdapter.getProperty(UniqueTurnoverDTO::getBiller, UniqueTurnoverDTO::setBiller));
        datePicker.valueProperty().bindBidirectional(beanAdapter.getProperty(UniqueTurnoverDTO::getDate, UniqueTurnoverDTO::setDate));
        noteTextArea.textProperty().bindBidirectional(beanAdapter.getProperty(UniqueTurnoverDTO::getNote, UniqueTurnoverDTO::setNote));
        Bindings.bindContentBidirectional(expenseInfoTable.getItems(), beanAdapter.getListProperty(UniqueTurnoverDTO::getPaymentInformations,
                                                                                                   UniqueTurnoverDTO::setPaymentInformations));

        Bind.comboBox(fixedTurnoverComboBox, beanAdapter.getProperty(UniqueTurnoverDTO::getFixedTurnover, UniqueTurnoverDTO::setFixedTurnover));
        Bind.comboBox(accountComboBox, beanAdapter.getProperty(UniqueTurnoverDTO::getAccount, UniqueTurnoverDTO::setAccount));
        Bind.comboBoxNullable(targetAccountComboBox,
                              beanAdapter.getProperty(UniqueTurnoverDTO::getTargetAccount, UniqueTurnoverDTO::setTargetAccount),
                              accountCrudService.findAllAsReference());

        initSinglePositionEditor();

        // Validierungen
        validationMap.put("biller", billerTextField);
        validationMap.put("date", datePicker);
        validationMap.put("account", accountComboBox);
        validationWrapper.register(beanAdapter.getProperty(UniqueTurnoverDTO::getBiller, UniqueTurnoverDTO::setBiller),
                                   beanAdapter.getProperty(UniqueTurnoverDTO::getDate, UniqueTurnoverDTO::setDate),
                                   beanAdapter.getProperty(UniqueTurnoverDTO::getAccount, UniqueTurnoverDTO::setAccount));
        validationWrapper.registerCustomValidation("singlePositionAmountValid",
                                                   singlePositionValueTextField.getTextField(),
                                                   () -> !singlePositionContainer.isVisible() || singlePositionValueTextField.isStringFormatValid()
                                                           ? ValidationResult.valid()
                                                           : ValidationResult.error("{amount.format.valid}"),
                                                   singlePositionValueTextField.getTextField().textProperty());
        validationMap.put("targetAccount", targetAccountComboBox);
        ObjectProperty<Reference<AccountDTO>> accountProperty =
                beanAdapter.getProperty(UniqueTurnoverDTO::getAccount, UniqueTurnoverDTO::setAccount);
        ObjectProperty<Reference<AccountDTO>> targetAccountProperty =
                beanAdapter.getProperty(UniqueTurnoverDTO::getTargetAccount, UniqueTurnoverDTO::setTargetAccount);
        validationWrapper.registerCustomValidation("targetAccountRequired",
                                                   targetAccountComboBox,
                                                   () -> isTransferSinglePosition() && targetAccountProperty.get() == null
                                                           ? ValidationResult.error("{attribute.notNull}")
                                                           : ValidationResult.valid(),
                                                   singlePositionDirectionComboBox.getSelectionModel().selectedItemProperty(),
                                                   targetAccountProperty);
        validationWrapper.registerCustomValidation("transferAccountsDistinct",
                                                   targetAccountComboBox,
                                                   () -> !isTransferSinglePosition()
                                                           || TransferAccountValidation.areDistinct(accountProperty.get(), targetAccountProperty.get())
                                                           ? ValidationResult.valid()
                                                           : ValidationResult.error("{turnover.transferAccounts.distinct}"),
                                                   singlePositionDirectionComboBox.getSelectionModel().selectedItemProperty(),
                                                   accountProperty,
                                                   targetAccountProperty);
        validationWrapper.setTabPane(tabPane);
    }

    private boolean isTransferSinglePosition() {
        if (!singlePositionContainer.isVisible()) {
            return false;
        }
        UniqueTurnoverInformationDTO position = singlePositionAdapter.getBean();
        return position != null && position.getDirection() == TurnoverDirection.TRANSFER;
    }

    private void initSinglePositionEditor() {
        BooleanBinding showTable = splitMode.or(Bindings.size(expenseInfoTable.getItems()).isNotEqualTo(1));
        positionsTableContainer.visibleProperty().bind(showTable);
        singlePositionContainer.visibleProperty().bind(showTable.not());

        List<Reference<CategoryDTO>> categories = categoryCrudService.readAll().stream().map(c -> new Reference<>(CategoryDTO.class, c.getId(), c.getName())).toList();
        ObjectProperty<Integer> valueProperty = singlePositionAdapter.getProperty(UniqueTurnoverInformationDTO::getValue, UniqueTurnoverInformationDTO::setValue);
        ObjectProperty<Reference<CategoryDTO>> categoryProperty = singlePositionAdapter.getProperty(UniqueTurnoverInformationDTO::getCategory,
                                                                                                    UniqueTurnoverInformationDTO::setCategory);
        ObjectProperty<TurnoverDirection> directionProperty = singlePositionAdapter.getProperty(UniqueTurnoverInformationDTO::getDirection,
                                                                                                UniqueTurnoverInformationDTO::setDirection);
        singlePositionValueTextField.integerValueProperty().bindBidirectional(valueProperty);
        Bind.comboBoxNullable(singlePositionCategoryComboBox, categoryProperty, categories);
        Bind.comboBox(singlePositionDirectionComboBox, directionProperty, Arrays.asList(TurnoverDirection.values()), TurnoverDirection.class);

        BooleanBinding transferDirection =
                singlePositionDirectionComboBox.getSelectionModel().selectedItemProperty().isEqualTo(TurnoverDirection.TRANSFER);
        BooleanBinding showTargetAccount = transferDirection.and(singlePositionContainer.visibleProperty());
        targetAccountContainer.visibleProperty().bind(showTargetAccount);
        targetAccountContainer.managedProperty().bind(showTargetAccount);
        splitButton.disableProperty().bind(transferDirection);

        // Der Adapter setzt dirty vor dem Schreiben in die Bean; diese Listener laufen danach.
        // Sein dirty-Flag wird sofort zurückgesetzt, damit Bean-Wechsel nicht als Änderung zählen.
        ChangeListener<Object> propagateChange = (obs, oldVal, newVal) -> {
            if (singlePositionAdapter.isDirty()) {
                singlePositionAdapter.setDirty(false);
                beanAdapter.setDirty(true);
                updateImportAmountWarning();
            }
        };
        valueProperty.addListener(propagateChange);
        categoryProperty.addListener(propagateChange);
        directionProperty.addListener(propagateChange);
        directionProperty.addListener((obs, oldVal, newVal) -> {
            if (newVal != TurnoverDirection.TRANSFER && beanAdapter.getBean() != null && beanAdapter.getBean().getTargetAccount() != null) {
                beanAdapter.getBean().setTargetAccount(null);
                beanAdapter.setDirty(true);
            }
        });

        expenseInfoTable.getItems().addListener((ListChangeListener<UniqueTurnoverInformationDTO>) change -> syncSinglePositionAdapter());
        splitMode.addListener((obs, wasSplit, isSplit) -> syncSinglePositionAdapter());
    }

    private void syncSinglePositionAdapter() {
        UniqueTurnoverInformationDTO target = null;
        if (!splitMode.get() && expenseInfoTable.getItems().size() == 1) {
            target = expenseInfoTable.getItems().getFirst();
        }
        if (!Objects.equals(singlePositionAdapter.getBean(), target)) {
            singlePositionAdapter.setBean(target);
        }
    }

    @Override
    protected void beanSet() {
        splitMode.set(false);
        syncSinglePositionAdapter();

        AccountTurnoverDTO accountTurnover = ObjectUtils.ifNull(beanAdapter.getBean(), UniqueTurnoverDTO::getAccountTurnover);
        importReceiverTextField.setText(ObjectUtils.ifNull(accountTurnover, AccountTurnoverDTO::getReceiver));
        importReferenceTextField.setText(ObjectUtils.ifNull(accountTurnover, AccountTurnoverDTO::getReference));
        importPostingTextTextField.setText(ObjectUtils.ifNull(accountTurnover, AccountTurnoverDTO::getPostingText));
        importAmountTextField.setText(bbCurrencyStringConverter.toString(ObjectUtils.ifNull(accountTurnover, AccountTurnoverDTO::getAmount)));
        updateImportAmountWarning();
    }

    private void updateImportAmountWarning() {
        if (beanAdapter.isEmpty().get() || beanAdapter.getBean().getAccountTurnover() == null) {
            importAmountTextField.setStyle("");
            amountWarningMessage.setVisible(false);
            return;
        }
        double turnoverValue = beanAdapter.getBean().getTotalValue();
        double importedValue = beanAdapter.getBean().getAccountTurnover().getAmount();
        if (turnoverValue == importedValue) {
            importAmountTextField.setStyle("");
            amountWarningMessage.setVisible(false);
        } else {
            importAmountTextField.setStyle("-fx-border-color: -color-warning-2;");
            amountWarningMessage.setVisible(true);
        }
    }

    @Override
    public boolean save() {
        UniqueTurnoverDTO bean = getBean();
        if (bean == null) {
            return false;
        }
        Predicate<UniqueTurnoverDTO> crudMethod = bean.getId() <= 0 ? crudService::create : crudService::update;
        boolean success = validate() && crudMethod.test(getBean());
        if (success) {
            beanAdapter.setDirty(false);
            onUpdate.accept(bean);
            return true;
        }
        return false;
    }

    @Override
    protected UniqueTurnoverDTO discardChanges() {
        return Optional.ofNullable(crudService.readById(Objects.requireNonNull(getBean()).getId())).orElseGet(this::createEmptyEntity);
    }

    @FXML
    private void delete(ActionEvent event) {
        UniqueTurnoverDTO bean = Objects.requireNonNull(getBean());
        String confirmationText = "Den Umsatz \"%s\" wirklich löschen?".formatted(bean.getBiller());
        Alert confirmationAlert = new Alert(AlertType.CONFIRMATION, confirmationText, ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = confirmationAlert.showAndWait();

        if (result.filter(ButtonType.YES::equals).isPresent()) {
            crudService.delete(bean.getId());
            setBean(null);
            onUpdate.accept(null);
        }
    }

    @FXML
    private void splitPositions(ActionEvent event) {
        if (isTransferSinglePosition()) {
            return;
        }
        expenseInfoTable.refresh();
        splitMode.set(true);
    }

    @FXML
    private void newUniqueExpenseInformation(ActionEvent event) {
        openUniqueExpenseInformationDetailView(new UniqueTurnoverInformationDTO());
    }

    @FXML
    private void editUniqueExpenseInformation(ActionEvent event) {
        openUniqueExpenseInformationDetailView(expenseInfoTable.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void deleteUniqueExpenseInformation(ActionEvent event) {
        UniqueTurnoverInformationDTO expInfo = expenseInfoTable.getSelectionModel().getSelectedItem();
        expenseInfoTable.getItems().remove(expInfo);
        updateImportAmountWarning();
        beanAdapter.setDirty(true);
    }

    private void updateTurnoverInformation(@Nullable UniqueTurnoverInformationDTO oldVal, UniqueTurnoverInformationDTO newVal) {
        // oldVal nicht null, wenn die Entity in der SubView verworfen wird, da aus der geklonten Backup-Bean wiederhergestellt wird.
        if (oldVal != null) {
            int replaceIndex = expenseInfoTable.getItems().indexOf(oldVal);
            if (replaceIndex != -1) {
                expenseInfoTable.getItems().set(replaceIndex, newVal);
            }
        } else {
            int index = expenseInfoTable.getItems().indexOf(newVal);
            if (index < 0) {
                expenseInfoTable.getItems().add(newVal);
            }
        }
        expenseInfoTable.refresh();
        updateImportAmountWarning();
        beanAdapter.setDirty(true);
    }

    private void openUniqueExpenseInformationDetailView(UniqueTurnoverInformationDTO uniqueTurnover) {
        try {
            var subEntityDetailView = uniqueTurnoverInformationDetailViewFactory.create(this::updateTurnoverInformation);
            Stage stage = stageBuilderProvider.get()
                                              .withModality(Modality.APPLICATION_MODAL)
                                              .withOwner(Window.getWindows().getFirst())
                                              .withFXMLResource(UNIQUE_TURNOVER_INFORMATION_VIEW.toString())
                                              .withView(subEntityDetailView)
                                              .build()
                                              .stage();
            subEntityDetailView.setBean(uniqueTurnover);
            subEntityDetailView.setStage(stage);
            stage.show();
        } catch (Exception e) {
            Alert alert = new Alert(AlertType.ERROR, languageManager.get("alert.viewCouldNotBeOpened"));
            alert.showAndWait();
            StackTraceAlert.createAndLog(languageManager.get("alert.viewCouldNotBeOpened"), e).showAndWait();
        }
    }

    @Override
    protected UniqueTurnoverDTO createEmptyEntity() {
        return UniqueTurnoverDTO.withSinglePosition();
    }
}
