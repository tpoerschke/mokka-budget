package de.timkodiert.mokka.validation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;

import atlantafx.base.theme.Styles;
import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.MessageInterpolator;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.bootstrapicons.BootstrapIcons;
import org.kordamp.ikonli.javafx.FontIcon;

import de.timkodiert.mokka.exception.TechnicalException;
import de.timkodiert.mokka.view.mdv_base.BeanAdapter;

public class ValidationWrapper<T> {

    private static final String STYLE_CLASS_ERROR = "validation-error"; // Für Controls, für die die PseudoClass (s.u.) nicht funktioniert

    private final MessageInterpolator messageInterpolator;
    private final BeanAdapter<T> beanAdapter;
    private final Map<String, Control> propertyNodeMap;
    private final Map<String, CustomValidation> customValidationMap = new HashMap<>();

    @Setter
    private @Nullable TabPane tabPane;

    @AssistedInject
    public ValidationWrapper(MessageInterpolator messageInterpolator,
                             @Assisted Map<String, Control> propertyNodeMap,
                             @Assisted BeanAdapter<T> beanAdapter) {
        this.messageInterpolator = messageInterpolator;
        this.beanAdapter = beanAdapter;
        this.propertyNodeMap = propertyNodeMap;
    }

    public boolean validate() {
        clearValidation();

        if (beanAdapter.getBean() == null) {
            return true;
        }

        Validator validator = Validation.byDefaultProvider().configure().messageInterpolator(messageInterpolator).buildValidatorFactory().getValidator();
        Set<ConstraintViolation<T>> violations = validator.validate(beanAdapter.getBean());

        Map<Control, List<String>> controlsWithMessages = new HashMap<>();
        violations.forEach(violation -> {
            String prop = violation.getPropertyPath().toString();
            if (propertyNodeMap.containsKey(prop)) {
                controlsWithMessages.computeIfAbsent(propertyNodeMap.get(prop), c -> new ArrayList<>()).add(violation.getMessage());
            }
        });

        customValidationMap.forEach((name, customValidation) -> {
            try {
                ValidationResult result = customValidation.validationSupplier().call();
                if (result.getType() != ValidationResult.ResultType.VALID) {
                    String interpolatedMessage = messageInterpolator.interpolate(result.getMessage(), new EmptyInterpolatorContext());
                    controlsWithMessages.computeIfAbsent(customValidation.control(), c -> new ArrayList<>()).add(interpolatedMessage);
                }
            } catch (Exception e) {
                throw TechnicalException.forProgrammingError(e.getMessage(), e);
            }
        });
        controlsWithMessages.forEach((control, messages) -> {
            control.setTooltip(new Tooltip(String.join("\n", messages)));
            switch (control) {
                case TableView<?> tv -> tv.getStyleClass().add(STYLE_CLASS_ERROR);
                case CheckBox cb -> cb.getStyleClass().add(STYLE_CLASS_ERROR);
                default -> control.pseudoClassStateChanged(Styles.STATE_DANGER, true);
            }
        });
        controlsWithMessages.keySet().forEach(this::findAndMarkTabContainer);
        return controlsWithMessages.isEmpty();
    }

    public void clearValidation() {
        propertyNodeMap.values().forEach(this::clearControlValidation);
        customValidationMap.values().forEach(customValidation -> clearControlValidation(customValidation.control()));
        if (tabPane != null) {
            tabPane.getTabs().forEach(tab -> tab.setGraphic(null));
        }
    }

    private void findAndMarkTabContainer(Parent node) {
        if (tabPane == null) {
            return;
        }
        Parent parent = node.getParent();
        if (parent == null) {
            return;
        }
        Optional<Tab> optTab = tabPane.getTabs().stream().filter(t -> t.getContent() == parent).findAny();
        if (optTab.isPresent()) {
            Label iconLabel = new Label();
            iconLabel.setGraphic(FontIcon.of(BootstrapIcons.EXCLAMATION));
            iconLabel.getStyleClass().add(Styles.DANGER);
            optTab.get().setGraphic(iconLabel);
            return;
        }
        findAndMarkTabContainer(parent);
    }

    private void clearControlValidation(Control control) {
        control.getStyleClass().remove(STYLE_CLASS_ERROR);
        control.pseudoClassStateChanged(Styles.STATE_DANGER, false);
        control.setTooltip(null);
    }

    // TODO: Ggf. sollte man hier (und im Zusammenspiel mit registerCustomValidation) verhindern, dass
    // Listener an Observables doppelt registriert werden
    public void register(Observable... observables) {
        Arrays.stream(observables).forEach(observable -> observable.addListener(o -> Platform.runLater(this::validate)));
    }

    public void registerCustomValidation(String name, Control control, Callable<ValidationResult> validationSupplier, Observable... observables) {
        CustomValidation customValidation = new CustomValidation(control, validationSupplier);
        customValidationMap.put(name, customValidation);
        Arrays.stream(observables).forEach(observable -> observable.addListener(o -> Platform.runLater(this::validate)));
    }
}
